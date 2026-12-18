// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.window;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;
import static micropolisj.presentation.compose.AboutPanelKt.aboutDialog;
import static micropolisj.presentation.compose.SettingsDialogKt.settingsDialog;
import static micropolisj.presentation.compose.budget.BudgetDialogKt.showBudgetDialog;
import static micropolisj.presentation.compose.status.StatusBarPanelKt.statusBarPanel;
import static micropolisj.presentation.compose.tools.ToolPalettePanelKt.palette;
import static micropolisj.subsystem.platform.InterfaceLook.zoomFactor;

import java.awt.BorderLayout;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.KeyboardFocusManager;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.beans.PropertyChangeListener;
import java.time.InstantSource;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.Supplier;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.setting.InterfaceTheme;
import micropolisj.foundation.timing.SuspendableScheduler;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CityListener;
import micropolisj.gameplay.EarthquakeListener;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import micropolisj.gameplay.setting.Speed;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.audio.CitySounds;
import micropolisj.presentation.client.budget.BudgetForm;
import micropolisj.presentation.client.game.GameActions;
import micropolisj.presentation.client.game.MenuWindows;
import micropolisj.presentation.client.game.PlayerViewState;
import micropolisj.presentation.client.loop.IdlePause;
import micropolisj.presentation.client.loop.PlayedCity;
import micropolisj.presentation.client.loop.SimulationListener;
import micropolisj.presentation.client.loop.SimulationLoop;
import micropolisj.presentation.client.map.MapCursor;
import micropolisj.presentation.client.map.MapZoom;
import micropolisj.presentation.client.map.PlayerViewReport;
import micropolisj.presentation.client.minimap.MiniMapModel;
import micropolisj.presentation.client.notification.MessageLog;
import micropolisj.presentation.client.notification.NotificationBoard;
import micropolisj.presentation.client.persistence.Autosave;
import micropolisj.presentation.client.persistence.AutosaveFolder;
import micropolisj.presentation.client.persistence.AutosaveRestore;
import micropolisj.presentation.client.persistence.CityFileNames;
import micropolisj.presentation.client.persistence.CityFiles;
import micropolisj.presentation.client.persistence.CityReader;
import micropolisj.presentation.client.persistence.UnsavedChanges;
import micropolisj.presentation.client.prompt.DialogDestructionPrompts;
import micropolisj.presentation.client.prompt.ErrorReporter;
import micropolisj.presentation.client.scenario.ScenarioAnnouncer;
import micropolisj.presentation.client.scenario.ScenarioVerdict;
import micropolisj.presentation.client.secret.Secrets;
import micropolisj.presentation.client.setting.LastCity;
import micropolisj.presentation.client.setting.RecentCities;
import micropolisj.presentation.client.setting.SettingsActions;
import micropolisj.presentation.client.setting.UserSettings;
import micropolisj.presentation.client.setting.WindowBounds;
import micropolisj.presentation.client.status.StatusBarModel;
import micropolisj.presentation.client.tool.ToolController;
import micropolisj.presentation.client.tool.ToolFeedback;
import micropolisj.presentation.client.tool.ToolOutcome;
import micropolisj.presentation.client.tool.ToolReactions;
import micropolisj.presentation.client.tool.ToolSelection;
import micropolisj.presentation.compose.Appearance;
import micropolisj.presentation.compose.demand.DemandGaugePanel;
import micropolisj.presentation.compose.graph.GraphPanel;
import micropolisj.presentation.compose.map.CityMapPanel;
import micropolisj.presentation.compose.sidepanel.SidePanel;
import micropolisj.presentation.compose.tools.ToolPalettePanel;
import micropolisj.presentation.views.input.ContentShortcuts;
import micropolisj.presentation.views.input.SpaceKey;
import micropolisj.presentation.views.input.ToolKeys;
import micropolisj.presentation.views.panel.FoldingPane;
import micropolisj.presentation.window.secret.SecretFinder;
import micropolisj.subsystem.audio.ClipSoundOutput;
import micropolisj.subsystem.platform.AppIcon;
import micropolisj.subsystem.platform.DesktopBrowser;
import micropolisj.subsystem.platform.InterfaceLook;
import micropolisj.subsystem.platform.SwingScheduler;
import org.jspecify.annotations.Nullable;

/** The main window: builds the parts of the user interface and connects them. */
// The Compose front end will replace this Swing class (docs/MIGRATION.md).
@SuppressWarnings({"PMD.CouplingBetweenObjects", "PMD.ExcessiveImports", "PMD.TooManyMethods"})
public final class MainWindow extends JFrame implements CityListener, EarthquakeListener {

  private static final String ACTIVE_WINDOW = "activeWindow";

  private final UserSettings settings;
  private final Supplier<City> cityFactory;
  private final CityMapPanel map;
  private final DemandGaugePanel demandGauge;
  private final MessageLog messages = new MessageLog();
  private final StatusBarModel status = new StatusBarModel();
  private final NotificationBoard notificationBoard;
  private final FoldingPane graphsFold;
  private final GraphPanel graphs;
  private final SidePanel sidePanel;
  private final ComposePromptDialog promptDialog =
      new ComposePromptDialog(this, STRINGS, this::currentTheme);
  private final SwingUserPrompts prompts =
      new SwingUserPrompts(this, promptDialog, this::currentTheme);
  private final DialogDestructionPrompts destructionPrompts =
      new DialogDestructionPrompts(promptDialog);
  private final SimulationLoop simulation;
  private final CitySounds sounds;
  private final IdlePause idle;
  private final ToolController tools;
  private final ToolOutcome strokes;
  private final MapCursor cursor;
  private final MapControls controls;
  private final MapZoom zoom;
  private final PlayerViewState playerView = new PlayerViewState();
  private final GameActions actions;
  private final ScenarioVerdict verdicts;
  private final SettingsActions preferences;
  private final CityFiles files;
  private final MainMenuBar menuBar;
  private final WindowPlacement placement;
  private final CityViews views;
  private final Secrets secrets;
  private final SecretFinder secretFinder;
  private final Autosave autosave;
  private final PlayedCity played;

  /**
   * @param cities creates the empty cities that are played, generated or loaded into
   * @param exit ends the program with the given status
   */
  public MainWindow(UserSettings settings, Supplier<City> cities, IntConsumer exit) {
    this.settings = settings;
    this.cityFactory = cities;
    City first = cities.get();
    ErrorReporter errors = new ErrorReporter(prompts, () -> exit.accept(1));
    SuspendableScheduler timers = new SuspendableScheduler(new SwingScheduler(errors::guard));
    map =
        new CityMapPanel(
            first.getMapSource(),
            settings.getOptions().zoom(),
            timers,
            settings.getOptions().theme(),
            zoomFactor());
    graphs = CityViews.graphs(first, settings.getOptions().theme(), zoomFactor());
    demandGauge = new DemandGaugePanel(settings.getOptions().theme(), zoomFactor());
    notificationBoard = new NotificationBoard(first.getMapSource());
    MiniMapModel miniMap = MiniMaps.forMap(first.getMapSource(), map.getState());
    sidePanel =
        new SidePanel(
            miniMap, messages, notificationBoard, settings.getOptions().theme(), zoomFactor());
    sidePanel.setCity(
        first.getEvaluation(),
        () -> first.getSettings().getOptions().gameLevel(),
        first.getCityEvents());
    views =
        new CityViews(
            map.getState(),
            miniMap,
            sidePanel,
            demandGauge::setCity,
            graphs.getBoard(),
            notificationBoard,
            messages,
            status);
    // the graphs below the map, as wide as it, folded until the player asks for them
    graphsFold = FoldingPane.foldedBelow(map.getPanel(), graphs.getPanel(), "main.graphs");

    UnsavedChanges changes = new UnsavedChanges();
    autosave =
        new Autosave(
            () -> AutosaveFolder.ofPlayer(System.getProperties()),
            InstantSource.system(),
            backgroundWriter(),
            () -> getPlayed().getStorage(),
            () -> settings.getOptions().autosave());
    simulation =
        new SimulationLoop(
            timers,
            () -> getPlayed().getSimulation(),
            () -> getPlayed().getSettings(),
            loopListener(changes));
    played = new PlayedCity(first, simulation, this, this, this::showCity, this::showName);
    idle =
        new IdlePause(
            timers,
            map.getState().getMotion()::setBlinking,
            () -> settings.getOptions().pauseInBackground(),
            () -> getPlayed().getSettings().getOptions().simSpeed(),
            status::showSpeed);
    secrets = new Secrets(settings, this::announceSecret);
    secretFinder = new SecretFinder(secrets::found);
    sounds =
        new CitySounds(
            new ClipSoundOutput(), () -> settings.getOptions().sound(), this::isOnScreen);
    strokes =
        new ToolOutcome(
            () -> getPlayed().getToolTarget(),
            () -> getPlayed().getCityMap(),
            toolFeedback(changes));
    tools =
        new ToolController(map.getState().getTools(), () -> getPlayed().getToolTarget(), strokes);
    controls =
        new MapControls(
            map.getState(), tools, settings, () -> getPlayed().getSettings().getOptions().autoGo());
    controls.showOptions();
    InterfaceLook.reduceMotion(settings.getOptions().reducedMotion());
    cursor = controls.getCursor();
    zoom = controls.getZoom();
    actions =
        new GameActions(
            () -> getPlayed().getSettings(),
            () -> getPlayed().getDisasters(),
            changes,
            simulation,
            settings,
            messages::appendCityMessage,
            destructionPrompts);
    verdicts =
        new ScenarioVerdict(
            actions::setSpeed, () -> SwingUtilities.invokeLater(() -> doNewCity(false)));
    preferences =
        new SettingsActions(
            settings,
            new SwingSettingsSurface(() -> getPlayed().getSettings(), map.getState(), zoom),
            this::reloadOptions);
    RecentCities recent = new RecentCities(settings, this::showRecentCities);
    files =
        new CityFiles(
            played,
            prompts,
            simulation,
            changes,
            recent,
            autosave,
            cities,
            () -> ScenarioDialog.choose(this, this::currentTheme),
            new ScenarioAnnouncer(
                () -> settings.getOptions().announceScenario(), messages::append));
    AutosaveRestore restore =
        new AutosaveRestore(files, autosave, new CityReader(cities), prompts, simulation, changes);
    MenuWindows windows = openedWindows();
    menuBar =
        new MainMenuBar(
            actions,
            preferences,
            files,
            restore,
            recent,
            zoom,
            windows,
            strokes,
            new MenuItems(errors));
    // the displays of the status panel are shortcuts, as in the original game
    demandGauge.onActivate(() -> errors.guard(sidePanel::showEvaluation));
    menuBar.showRecentCities(settings.getRecentCities());
    setJMenuBar(menuBar);

    buildLayout(
        () -> errors.guard(() -> actions.viewBudget(this::showBudgetWindow)),
        speed -> errors.guard(() -> chooseSpeed(speed)));
    pack();
    setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
    placement = new WindowPlacement(settings, MainWindow::screenBounds);
    restoreWindowBounds();
    bindKeys(errors);

    controls.connect(panner()::isHeld, errors::guard);
    addWindowListener(closingListener());
    addWindowStateListener(e -> trackBounds());
    addWindowStateListener(e -> idle.setMinimized((e.getNewState() & ICONIFIED) != 0));
    trackForeground();
    addComponentListener(boundsTracker());

    // start things up
    played.start();
    views.showStatus(first);
    reloadOptions();
    simulation.start();
    files.markSaved();
  }

  /** Follows the active window of the application, so that our own dialogs are no background. */
  private void trackForeground() {
    PropertyChangeListener foreground = e -> idle.setInForeground(e.getNewValue() != null);
    KeyboardFocusManager focus = KeyboardFocusManager.getCurrentKeyboardFocusManager();
    focus.addPropertyChangeListener(ACTIVE_WINDOW, foreground);
    addWindowListener(
        new WindowAdapter() {
          @Override
          public void windowClosed(WindowEvent e) {
            focus.removePropertyChangeListener(ACTIVE_WINDOW, foreground);
          }
        });
  }

  /** Used by controls that are built before the actions, and clicked only afterwards. */
  private void chooseSpeed(Speed speed) {
    actions.chooseSpeed(speed);
  }

  /** Looked up on every use, because the city is replaced. */
  private City getPlayed() {
    return played.city();
  }

  private InterfaceTheme currentTheme() {
    return preferences.currentTheme();
  }

  private SpaceKey panner() {
    SpaceKey space = new SpaceKey(map.getState()::isPointerInside);
    KeyboardFocusManager keyboard = KeyboardFocusManager.getCurrentKeyboardFocusManager();
    keyboard.addKeyEventDispatcher(space);
    addWindowListener(
        new WindowAdapter() {
          @Override
          public void windowDeactivated(WindowEvent e) {
            space.reset();
          }

          @Override
          public void windowClosed(WindowEvent e) {
            keyboard.removeKeyEventDispatcher(space);
          }
        });
    return space;
  }

  private void watchTypedKeys() {
    KeyboardFocusManager keyboard = KeyboardFocusManager.getCurrentKeyboardFocusManager();
    keyboard.addKeyEventDispatcher(secretFinder);
    addWindowListener(
        new WindowAdapter() {
          @Override
          public void windowClosed(WindowEvent e) {
            keyboard.removeKeyEventDispatcher(secretFinder);
          }
        });
  }

  private void announceSecret(String announcement) {
    messages.append(announcement);
    menuBar.setSecretsVisible(true);
  }

  // a daemon, so that it never keeps the game running; an interrupted write damages nothing
  @SuppressWarnings("PMD.DoNotUseThreads") // file access must stay off the event dispatch thread
  private static Executor backgroundWriter() {
    return Executors.newSingleThreadExecutor(Thread.ofPlatform().daemon().factory());
  }

  private void buildLayout(Runnable openBudget, Consumer<Speed> chooseSpeed) {
    setIconImages(AppIcon.windowImages());
    // the tools keep their width, the side panel takes as much as the player gives it
    ToolPalettePanel bar = palette(this::useTool, this::currentTheme, InterfaceLook::zoomFactor);
    FoldingPane mapWithTools = FoldingPane.fixedLeftOf(bar, graphsFold, "main.tools_caption");
    add(FoldingPane.rightOf(mapWithTools, sidePanel.getPanel(), "side.panel"), BorderLayout.CENTER);
    listenForToolKeys(bar);
    PlayerViewReport.start(map.getState().getView(), playerView);
    add(
        statusBarPanel(
            demandGauge.getPanel(),
            status,
            this::currentTheme,
            InterfaceLook::zoomFactor,
            openBudget,
            chooseSpeed),
        BorderLayout.PAGE_START);
  }

  private void bindKeys(ErrorReporter errors) {
    watchTypedKeys();
    if (getContentPane() instanceof JComponent content) {
      ContentShortcuts.bind(
          content,
          zoom::step,
          () -> {
            sounds.stopAll();
            if (!tools.cancelStroke()) {
              notificationBoard.dismiss();
            }
          },
          () -> actions.chooseSpeed(Speed.PAUSED));
      ContentShortcuts.bindSpeeds(content, speed -> errors.guard(() -> actions.chooseSpeed(speed)));
    }
  }

  private void useTool(@Nullable MicropolisTool tool) {
    tools.setTool(tool);
    sounds.playTool(tool);
    playerView.selectTool(tool);
    // the cursor takes the shape and the color of the new tool at once
    cursor.show();
  }

  private void listenForToolKeys(ToolSelection palette) {
    ToolKeys keys = new ToolKeys(palette, e -> equals(SwingUtilities.getRoot(e.getComponent())));
    KeyboardFocusManager keyboard = KeyboardFocusManager.getCurrentKeyboardFocusManager();
    keyboard.addKeyEventDispatcher(keys);
    addWindowListener(
        new WindowAdapter() {
          @Override
          public void windowDeactivated(WindowEvent e) {
            keys.release();
          }

          @Override
          public void windowClosed(WindowEvent e) {
            keyboard.removeKeyEventDispatcher(keys);
          }
        });
  }

  /** Continues the last city, or asks the player what to play. */
  public void start() {
    new LastCity(settings, files::openRecent).resumeOr(() -> doNewCity(true));
  }

  /** Shows the dialog to start a new city or load a saved one. */
  public void doNewCity(boolean firstTime) {
    simulation.whilePaused(
        () -> NewCityDialog.show(this, !firstTime, settings, cityFactory, files, preferences));
  }

  private void closeWindow() {
    if (files.mayDiscard()) {
      persistWindowBounds();
      dispose();
    }
  }

  /**
   * Restores the window bounds and maximized state from the previous session. On the first start
   * (nothing stored yet) and when the stored bounds are no longer usable (e.g. a disconnected
   * monitor), the window starts maximized.
   */
  private void restoreWindowBounds() {
    Optional<WindowBounds> saved = placement.restorable();
    saved.ifPresentOrElse(
        bounds -> setBounds(bounds.x(), bounds.y(), bounds.width(), bounds.height()),
        () -> setLocationRelativeTo(null));

    // Remember the normal bounds before maximizing so that restoring the window later
    // returns to this size instead of the full-screen size.
    placement.setNormalBounds(getBounds());
    if (saved.map(WindowBounds::maximized).orElse(true)) {
      setExtendedState(MAXIMIZED_BOTH);
    }
  }

  private void persistWindowBounds() {
    placement.persist(getBounds(), isMaximized());
  }

  private void trackBounds() {
    placement.track(getBounds(), isMaximized());
  }

  private boolean isMaximized() {
    return (getExtendedState() & MAXIMIZED_BOTH) == MAXIMIZED_BOTH;
  }

  /** Usable area of every screen (without taskbar/dock insets), for validating restored bounds. */
  private static List<Rectangle> screenBounds() {
    if (GraphicsEnvironment.isHeadless()) {
      return List.of();
    }
    return Arrays.stream(GraphicsEnvironment.getLocalGraphicsEnvironment().getScreenDevices())
        .map(GraphicsDevice::getDefaultConfiguration)
        .map(MainWindow::usableBounds)
        .toList();
  }

  static Rectangle usableBounds(GraphicsConfiguration config) {
    Rectangle bounds = new Rectangle(config.getBounds());
    Insets insets = Toolkit.getDefaultToolkit().getScreenInsets(config);
    bounds.x += insets.left;
    bounds.y += insets.top;
    bounds.width -= insets.left + insets.right;
    bounds.height -= insets.top + insets.bottom;
    return bounds;
  }

  private boolean isOnScreen(CityLocation location) {
    return controls.isOnScreen(location);
  }

  @Override
  public void earthquakeStarted() {
    simulation.startEarthquake();
  }

  @Override
  public void cityMessage(MicropolisMessage message, @Nullable CityLocation loc) {
    if (settings.getOptions().shows(message)) {
      messages.appendCityMessage(message);
      notificationBoard.cityMessage(message, loc);
      controls.follow(loc);
    }
    verdicts.received(message);
  }

  @Override
  public void censusChanged() {
    secretFinder.scanned(getPlayed().getCityMap());
  }

  @Override
  public void fundsChanged() {
    status.showFunds(getPlayed().getBudget());
  }

  @Override
  public void optionsChanged() {
    reloadOptions();
  }

  @Override
  public void citySound(Sound sound, CityLocation loc) {
    sounds.play(sound, loc);
  }

  private void showRecentCities() {
    menuBar.showRecentCities(settings.getRecentCities());
  }

  private void reloadOptions() {
    menuBar.showOptions(
        getPlayed().getSettings().getOptions(),
        settings.getOptions().sound(),
        settings.getOptions().announceScenario(),
        map.getState().getInterpolationMode(),
        settings.getOptions().undo());
    menuBar.setSecretsVisible(secrets.isAnyFound());
    Appearance.apply(preferences.currentTheme(), zoomFactor(), demandGauge, sidePanel, graphs, map);
    idle.update();
  }

  private void showBudgetWindow() {
    simulation.whilePaused(() -> {
      showBudgetDialog(
          this,
          BudgetForm.from(
              getPlayed().getBudget(), getPlayed().getBudgetNumbers(), getPlayed().getSettings()),
          preferences.currentTheme(),
          zoomFactor());
    });
  }

  /** Shows a city that replaced the one played before. */
  private void showCity(City city) {
    strokes.forgetStrokes();
    views.show(city);
    reloadOptions();
  }

  private void showName(Optional<String> cityName) {
    setTitle(CityFileNames.caption(cityName));
    status.showName(cityName);
  }

  private SimulationListener loopListener(UnsavedChanges changes) {
    return new SimulationListener() {

      @Override
      public void budgetDue() {
        tools.whenIdle(MainWindow.this::showBudgetWindow);
      }

      @Override
      public void stepped() {
        status.showCensus(
            getPlayed().getSimulation().time(), getPlayed().getPopulation().getAsInt());
        changes.simulationStepped();
        autosave.cityChanged();
      }

      @Override
      public void shake(int step) {
        map.getState().getMotion().shake(step);
      }
    };
  }

  private ToolFeedback toolFeedback(UnsavedChanges changes) {
    return new ToolReactions(
        () -> simulation.askPaused(destructionPrompts::confirmDemolition),
        (x, y) -> {
          notificationBoard.showZoneStatus(x, y, getPlayed().getZoneQuery().statusAt(x, y));
          secretFinder.queried(x, y);
        },
        () -> {
          changes.playerActed();
          autosave.cityChanged();
        },
        messages::appendCityMessage,
        this::citySound);
  }

  private MenuWindows openedWindows() {
    return new MenuWindows() {
      @Override
      public void newCity() {
        doNewCity(false);
      }

      @Override
      public void settings() {
        simulation.whilePaused(() ->
            settingsDialog(
                    MainWindow.this, preferences.currentOptions(), zoomFactor(), preferences::apply)
                .setVisible(true));
      }

      @Override
      public void about() {
        simulation.whilePaused(() ->
            aboutDialog(
                    MainWindow.this,
                    preferences.currentTheme(),
                    zoomFactor(),
                    new DesktopBrowser()::open)
                .setVisible(true));
      }

      @Override
      public void secrets() {
        simulation.whilePaused(
            () -> prompts.showInformation(STRINGS.getString("secrets.title"), secrets.list()));
      }

      @Override
      public void exit() {
        closeWindow();
      }
    };
  }

  private ComponentAdapter boundsTracker() {
    return new ComponentAdapter() {
      @Override
      public void componentResized(ComponentEvent e) {
        trackBounds();
      }

      @Override
      public void componentMoved(ComponentEvent e) {
        trackBounds();
      }
    };
  }

  private WindowAdapter closingListener() {
    return new WindowAdapter() {
      @Override
      public void windowClosing(WindowEvent e) {
        closeWindow();
      }

      @Override
      public void windowClosed(WindowEvent e) {
        // Fallback for close paths that bypass closeWindow(); persisting twice is harmless.
        persistWindowBounds();
        simulation.stop();
      }
    };
  }
}
