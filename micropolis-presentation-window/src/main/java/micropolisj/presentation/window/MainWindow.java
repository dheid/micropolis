// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.window;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.KeyboardFocusManager;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.beans.PropertyChangeListener;
import java.nio.file.Path;
import java.time.InstantSource;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.function.IntConsumer;
import java.util.function.Supplier;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingUtilities;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CityListener;
import micropolisj.gameplay.EarthquakeListener;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import micropolisj.gameplay.setting.Speed;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.audio.CitySounds;
import micropolisj.presentation.client.persistence.Autosave;
import micropolisj.presentation.client.persistence.AutosaveFolder;
import micropolisj.presentation.client.persistence.CityReader;
import micropolisj.presentation.client.prompt.ErrorReporter;
import micropolisj.presentation.client.scenario.ScenarioVerdict;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.presentation.views.dialog.AboutDialog;
import micropolisj.presentation.views.dialog.BudgetDialog;
import micropolisj.presentation.views.dialog.ScenarioDialog;
import micropolisj.presentation.views.input.ContentShortcuts;
import micropolisj.presentation.views.input.MapCursor;
import micropolisj.presentation.views.input.SpaceKey;
import micropolisj.presentation.views.input.ToolKeys;
import micropolisj.presentation.views.input.ToolSelection;
import micropolisj.presentation.views.panel.DemandButton;
import micropolisj.presentation.views.panel.DemandIndicator;
import micropolisj.presentation.views.panel.EvaluationPane;
import micropolisj.presentation.views.panel.GraphsPane;
import micropolisj.presentation.views.panel.MessagesPane;
import micropolisj.presentation.views.panel.MiniMapPanel;
import micropolisj.presentation.views.panel.NotificationPane;
import micropolisj.presentation.views.panel.StatusPanel;
import micropolisj.presentation.views.panel.ToolPalette;
import micropolisj.presentation.views.setting.LastCity;
import micropolisj.presentation.views.setting.SettingsDialog;
import micropolisj.presentation.views.setting.UserSettings;
import micropolisj.presentation.views.setting.WindowBounds;
import micropolisj.presentation.window.secret.SecretFinder;
import micropolisj.presentation.window.secret.Secrets;
import micropolisj.subsystem.audio.ClipSoundOutput;
import micropolisj.subsystem.platform.AppIcon;
import micropolisj.subsystem.platform.InterfaceLook;
import micropolisj.subsystem.platform.Spacing;
import micropolisj.subsystem.platform.SuspendableScheduler;
import micropolisj.subsystem.platform.SwingScheduler;
import micropolisj.subsystem.render.AutoGoto;
import micropolisj.subsystem.render.MicropolisDrawingArea;
import org.jspecify.annotations.Nullable;

/** The main window: builds the parts of the user interface and connects them. */
public final class MainWindow extends JFrame implements CityListener, EarthquakeListener {

  private static final String ACTIVE_WINDOW = "activeWindow";

  private final UserSettings settings;
  private final Supplier<City> cityFactory;
  private final IntConsumer exit;
  private final MicropolisDrawingArea drawingArea;
  private final JScrollPane drawingAreaScroll;
  private final DemandIndicator demandInd = new DemandIndicator();
  private final DemandButton demandButton = new DemandButton(demandInd);
  private final MessagesPane messagesPane = new MessagesPane();
  private final StatusPanel status = new StatusPanel();
  private final MiniMapPanel miniMap;
  private final NotificationPane notificationPane;
  private final EvaluationPane evaluationPane;
  private final GraphsPane graphsPane;
  private final SwingUserPrompts prompts = new SwingUserPrompts(this);
  private final SwingDestructionPrompts destructionPrompts = new SwingDestructionPrompts(this);
  private final SimulationLoop simulation;
  private final CitySounds sounds;
  private final IdlePause idle;
  private final ToolController tools;
  private final ToolOutcome strokes;
  private final MapCursor cursor;
  private final AutoGoto autoGoto;
  private final ZoomController zoom;
  private final GameActions actions;
  private final ScenarioVerdict verdicts;
  private final SettingsActions preferences;
  private final CityFiles files;
  private final MainMenuBar menuBar;
  private final WindowPlacement placement;
  private final CityViews views;
  private final Secrets secrets;
  private final Autosave autosave;
  private City engine;

  /**
   * @param cities creates the empty cities that are played, generated or loaded into
   * @param exit ends the program with the given status
   */
  public MainWindow(UserSettings settings, Supplier<City> cities, IntConsumer exit) {
    this.exit = exit;
    this.settings = settings;
    this.cityFactory = cities;
    engine = cities.get();
    setIconImages(AppIcon.windowImages());

    drawingArea = new MicropolisDrawingArea(engine.getMapSource());
    applyViewOptions();
    drawingAreaScroll = new JScrollPane(drawingArea);
    graphsPane = new GraphsPane(engine.getHistory(), engine.getCityEvents());
    evaluationPane =
        new EvaluationPane(
            engine.getEvaluation(),
            () -> engine.getSettings().getOptions().gameLevel(),
            engine.getCityEvents());
    notificationPane = new NotificationPane(engine.getMapSource());
    miniMap = new MiniMapPanel(engine.getMapSource(), drawingArea, drawingAreaScroll);
    views =
        new CityViews(
            drawingArea,
            miniMap,
            evaluationPane,
            demandInd,
            graphsPane,
            notificationPane,
            messagesPane,
            status);

    UnsavedChanges changes = new UnsavedChanges();
    autosave =
        new Autosave(
            () -> new AutosaveFolder(autosaveDirectory()),
            InstantSource.system(),
            backgroundWriter(),
            () -> getPlayed().getStorage(),
            () -> settings.getOptions().autosave());
    ErrorReporter errors = new ErrorReporter(prompts, () -> exit.accept(1));
    SuspendableScheduler timers = new SuspendableScheduler(new SwingScheduler(errors::guard));
    simulation =
        new SimulationLoop(
            timers,
            () -> getPlayed().getSimulation(),
            () -> getPlayed().getSettings(),
            loopListener(changes));
    idle =
        new IdlePause(
            timers,
            drawingArea::setBlinking,
            () -> settings.getOptions().pauseInBackground(),
            () -> engine.getSettings().getOptions().simSpeed());
    secrets = new Secrets(settings, this::announceSecret);
    sounds =
        new CitySounds(
            new ClipSoundOutput(), () -> settings.getOptions().sound(), this::isOnScreen);
    strokes =
        new ToolOutcome(
            () -> getPlayed().getToolTarget(),
            () -> getPlayed().getCityMap(),
            toolFeedback(changes));
    tools = new ToolController(drawingArea, () -> getPlayed().getToolTarget(), strokes);
    cursor = new MapCursor(drawingArea, tools);
    autoGoto =
        new AutoGoto(
            () -> getPlayed().getSettings().getOptions().autoGo(),
            tools::isDrawing,
            drawingArea,
            drawingAreaScroll.getViewport());
    zoom = new ZoomController(drawingArea, drawingAreaScroll, settings);
    actions =
        new GameActions(
            () -> getPlayed().getSettings(),
            () -> getPlayed().getDisasters(),
            changes,
            simulation,
            settings,
            messagesPane::appendCityMessage,
            destructionPrompts);
    verdicts =
        new ScenarioVerdict(
            actions::setSpeed, () -> SwingUtilities.invokeLater(() -> doNewCity(false)));
    preferences =
        new SettingsActions(
            () -> getPlayed().getSettings(), settings, drawingArea, zoom, this::reloadOptions);
    RecentCities recent = new RecentCities(settings, this::showRecentCities);
    files =
        new CityFiles(
            shownCity(),
            prompts,
            simulation,
            changes,
            recent,
            autosave,
            cities,
            () -> ScenarioDialog.choose(this));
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
    status.openBudgetWith(() -> errors.guard(() -> actions.viewBudget(windows::budget)));
    demandButton.addActionListener(event -> errors.guard(windows::evaluation));
    menuBar.showRecentCities(settings.getRecentCities());
    setJMenuBar(menuBar);

    buildLayout();
    pack();
    setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
    placement = new WindowPlacement(settings, MainWindow::screenBounds);
    restoreWindowBounds();
    bindKeys(errors);

    listenForMouse(errors);
    addWindowListener(closingListener());
    addWindowStateListener(e -> trackBounds());
    addWindowStateListener(e -> idle.setMinimized((e.getNewState() & ICONIFIED) != 0));
    trackForeground();
    addComponentListener(boundsTracker());

    // start things up
    engine.getCityEvents().subscribe(this);
    engine.getMapEvents().addEarthquakeListener(this);
    views.showStatus(engine);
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

  /** Looked up on every use, because the city is replaced. */
  private City getPlayed() {
    return shownCity().city();
  }

  private void listenForMouse(ErrorReporter errors) {
    MouseAdapter mouse =
        new MapMouseListener(
            new MouseStrokes(drawingArea, tools),
            cursor,
            panner(),
            drawingArea,
            wheel()::turn,
            errors);
    drawingArea.addMouseListener(mouse);
    drawingArea.addMouseMotionListener(mouse);
    drawingArea.addMouseWheelListener(mouse);
  }

  private DragPanner panner() {
    SpaceKey space = new SpaceKey(() -> drawingArea.getMousePosition() != null);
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
    return new DragPanner(drawingAreaScroll, space::isHeld);
  }

  private void watchTypedKeys() {
    SecretFinder secretFinder = secrets.getFinder();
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
    messagesPane.append(announcement);
    menuBar.setSecretsVisible(true);
  }

  private MapWheel wheel() {
    return new MapWheel(() -> settings.getOptions().wheel(), zoom::step, drawingAreaScroll);
  }

  // a daemon, so that it never keeps the game running; an interrupted write damages nothing
  @SuppressWarnings("PMD.DoNotUseThreads") // file access must stay off the event dispatch thread
  private static Executor backgroundWriter() {
    return Executors.newSingleThreadExecutor(Thread.ofPlatform().daemon().factory());
  }

  private static Path autosaveDirectory() {
    return Path.of(System.getProperty("user.home"), ".micropolis", "autosave");
  }

  private void buildLayout() {
    JPanel mainArea = new JPanel(new BorderLayout());
    add(mainArea, BorderLayout.CENTER);
    mainArea.add(drawingAreaScroll);
    ToolPalette palette = new ToolPalette(this::useTool);
    mainArea.add(palette, BorderLayout.LINE_START);
    listenForToolKeys(palette);

    Box evalGraphsBox = new Box(BoxLayout.PAGE_AXIS);
    mainArea.add(evalGraphsBox, BorderLayout.PAGE_END);
    graphsPane.setVisible(false);
    evalGraphsBox.add(graphsPane);
    evaluationPane.setVisible(false);
    evalGraphsBox.add(evaluationPane);

    add(buildSidebar(), BorderLayout.LINE_START);
  }

  private JPanel buildSidebar() {
    JPanel sidebar = new JPanel(new GridBagLayout());

    GridBagConstraints constraints = new GridBagConstraints();
    constraints.gridx = 0;
    constraints.gridy = 0;
    constraints.anchor = GridBagConstraints.LAST_LINE_START;
    constraints.insets = Spacing.insets(4, 4, 4, 4);
    constraints.weightx = 1.0;
    sidebar.add(demandButton, constraints);

    constraints.gridx = 1;
    constraints.weightx = 0.0;
    constraints.fill = GridBagConstraints.BOTH;
    constraints.insets = Spacing.insets(4, 20, 4, 4);
    sidebar.add(status, constraints);

    constraints.gridx = 0;
    constraints.gridy = 1;
    constraints.gridwidth = 2;
    constraints.anchor = GridBagConstraints.PAGE_START;
    constraints.insets = Spacing.insets(0, 0, 0, 0);
    sidebar.add(miniMap, constraints);

    constraints.gridy = 2;
    constraints.weighty = 1.0;
    JScrollPane messages = new JScrollPane(messagesPane);
    messages.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
    messages.setPreferredSize(new Dimension(0, 0));
    messages.setMinimumSize(new Dimension(0, 0));
    sidebar.add(messages, constraints);

    constraints.gridy = 3;
    constraints.weighty = 0.0;
    sidebar.add(notificationPane, constraints);
    return sidebar;
  }

  private void bindKeys(ErrorReporter errors) {
    watchTypedKeys();
    SidePanes sidePanes = new SidePanes(notificationPane, evaluationPane, graphsPane);
    if (getContentPane() instanceof JComponent content) {
      ContentShortcuts.bind(
          content,
          zoom::step,
          () -> {
            sounds.stopAll();
            if (!tools.cancelStroke()) {
              sidePanes.closeOne();
            }
          },
          () -> actions.chooseSpeed(Speed.PAUSED));
      ContentShortcuts.bindSpeeds(content, speed -> errors.guard(() -> actions.chooseSpeed(speed)));
    }
    ContentShortcuts.bindMap(drawingArea, cursor::apply);
    ContentShortcuts.bindCursor(drawingArea, cursor);
    // the mini map moves the view with the keys, as a click of the mouse does
    ContentShortcuts.bindPan(miniMap.getView(), drawingAreaScroll);
    drawingArea.addFocusListener(
        new FocusAdapter() {
          @Override
          public void focusGained(FocusEvent event) {
            errors.guard(cursor::show);
          }
        });
  }

  private void useTool(@Nullable MicropolisTool tool) {
    tools.setTool(tool);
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
    simulation.whilePaused(() ->
        new NewCityDialog(this, !firstTime, settings, cityFactory, files, () -> exit.accept(0))
            .setVisible(true));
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

  private static Rectangle usableBounds(GraphicsConfiguration config) {
    Rectangle bounds = new Rectangle(config.getBounds());
    Insets insets = Toolkit.getDefaultToolkit().getScreenInsets(config);
    bounds.x += insets.left;
    bounds.y += insets.top;
    bounds.width -= insets.left + insets.right;
    bounds.height -= insets.top + insets.bottom;
    return bounds;
  }

  private boolean isOnScreen(CityLocation location) {
    return drawingAreaScroll
        .getViewport()
        .getViewRect()
        .contains(drawingArea.getTileBounds(location.getX(), location.getY()));
  }

  @Override
  public void earthquakeStarted() {
    simulation.startEarthquake();
  }

  @Override
  public void cityMessage(MicropolisMessage message, @Nullable CityLocation loc) {
    if (settings.getOptions().shows(message)) {
      messagesPane.appendCityMessage(message);
      notificationPane.cityMessage(message, loc);
      autoGoto.follow(loc);
    }
    verdicts.received(message);
  }

  @Override
  public void censusChanged() {
    secrets.getFinder().scanned(engine.getCityMap());
  }

  @Override
  public void fundsChanged() {
    status.showFunds(engine.getBudget());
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

  /** Applies the stored options that say how the map is drawn. */
  private void applyViewOptions() {
    drawingArea.selectTileSize(settings.getOptions().zoom());
    drawingArea.setReducedMotion(settings.getOptions().reducedMotion());
    InterfaceLook.reduceMotion(settings.getOptions().reducedMotion());
    drawingArea.setInterpolationMode(settings.getOptions().interpolation());
  }

  private void reloadOptions() {
    menuBar.showOptions(
        engine.getSettings().getOptions(),
        settings.getOptions().sound(),
        drawingArea.getInterpolationMode(),
        settings.getOptions().undo());
    menuBar.setSecretsVisible(secrets.isAnyFound());
    idle.update();
  }

  private void showBudgetWindow() {
    simulation.whilePaused(() -> {
      BudgetDialog dialog =
          new BudgetDialog(
              this, engine.getBudget(), engine.getBudgetNumbers(), engine.getSettings());
      dialog.setModal(true);
      dialog.setVisible(true);
    });
  }

  /** The views of the city being played. */
  private CityHost shownCity() {
    return new CityHost() {
      @Override
      public City city() {
        return engine;
      }

      @Override
      public void play(City city) {
        simulation.whilePaused(() -> {
          engine.getCityEvents().unsubscribe(MainWindow.this);
          engine.getMapEvents().removeEarthquakeListener(MainWindow.this);
          engine = city;
          strokes.forgetStrokes();
          engine.getCityEvents().subscribe(MainWindow.this);
          engine.getMapEvents().addEarthquakeListener(MainWindow.this);
          simulation.cancelEarthquake();

          views.show(engine);
          reloadOptions();
        });
      }

      @Override
      public void captionChanged(String caption) {
        setTitle(caption);
      }
    };
  }

  private SimulationListener loopListener(UnsavedChanges changes) {
    return new SimulationListener() {

      @Override
      public void budgetDue() {
        tools.whenIdle(MainWindow.this::showBudgetWindow);
      }

      @Override
      public void stepped() {
        status.showCensus(engine.getSimulation().time(), engine.getPopulation().getAsInt());
        changes.simulationStepped();
        autosave.cityChanged();
      }

      @Override
      public void shake(int step) {
        drawingArea.shake(step);
      }
    };
  }

  private ToolFeedback toolFeedback(UnsavedChanges changes) {
    return new ToolFeedback() {

      @Override
      public boolean confirmDemolition() {
        return simulation.askPaused(destructionPrompts::confirmDemolition);
      }

      @Override
      public void queried(int x, int y) {
        notificationPane.showZoneStatus(x, y, engine.getZoneQuery().statusAt(x, y));
        secrets.getFinder().queried(x, y);
      }

      @Override
      public void built() {
        changes.playerActed();
        autosave.cityChanged();
      }

      @Override
      public void message(MicropolisMessage message) {
        messagesPane.appendCityMessage(message);
      }

      @Override
      public void sound(Sound sound, CityLocation location) {
        citySound(sound, location);
      }
    };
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
            new SettingsDialog(MainWindow.this, preferences.currentOptions(), preferences::apply)
                .setVisible(true));
      }

      @Override
      public void budget() {
        showBudgetWindow();
      }

      @Override
      public void evaluation() {
        evaluationPane.setVisible(true);
      }

      @Override
      public void graphs() {
        graphsPane.setVisible(true);
      }

      @Override
      public void about() {
        simulation.whilePaused(() -> new AboutDialog(MainWindow.this).setVisible(true));
      }

      @Override
      public void secrets() {
        simulation.whilePaused(() ->
            prompts.showInformation(GuiStrings.STRINGS.getString("secrets.title"), secrets.list()));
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
