// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.window;

import static micropolisj.presentation.client.game.ManualOpening.openManual;
import static micropolisj.presentation.client.game.UpdateAnnouncement.announce;
import static micropolisj.presentation.client.game.UpdateAnnouncement.check;
import static micropolisj.presentation.client.game.UpdateAtStart.run;
import static micropolisj.presentation.client.query.ZoneAnswer.forZone;
import static micropolisj.presentation.client.query.ZoneDistrict.atTile;
import static micropolisj.presentation.client.text.GuiStrings.STRINGS;
import static micropolisj.presentation.compose.TimeTravelDialogKt.chooseMoment;
import static micropolisj.presentation.compose.about.AboutDialogKt.showAboutDialog;
import static micropolisj.presentation.compose.goal.GoalsDialogKt.showGoalsDialog;
import static micropolisj.presentation.compose.report.ReportDialogKt.showProblemReport;
import static micropolisj.presentation.compose.rules.RulesDialogKt.showRulesDialog;
import static micropolisj.presentation.compose.settings.SettingsDialogKt.showSettingsDialog;

import java.awt.EventQueue;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.InstantSource;
import java.time.ZoneId;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.SplittableRandom;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.Supplier;
import kotlin.Unit;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.setting.InterfaceTheme;
import micropolisj.foundation.timing.SuspendableScheduler;
import micropolisj.foundation.view.MapSource;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CityListener;
import micropolisj.gameplay.EarthquakeListener;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.setting.Speed;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.ambience.Ambience;
import micropolisj.presentation.client.ambience.AmbienceScene;
import micropolisj.presentation.client.audio.BudgetSounds;
import micropolisj.presentation.client.audio.BuildSounds;
import micropolisj.presentation.client.audio.BuildingVoices;
import micropolisj.presentation.client.audio.CityMood;
import micropolisj.presentation.client.audio.CitySounds;
import micropolisj.presentation.client.audio.CrowdReactions;
import micropolisj.presentation.client.audio.InterfaceSounds;
import micropolisj.presentation.client.audio.MapMadeSound;
import micropolisj.presentation.client.audio.MessageSounds;
import micropolisj.presentation.client.audio.SoundChoices;
import micropolisj.presentation.client.audio.SoundPacing;
import micropolisj.presentation.client.audio.SoundRepeats;
import micropolisj.presentation.client.audio.SoundSet;
import micropolisj.presentation.client.audio.SoundStage;
import micropolisj.presentation.client.audio.SoundVariants;
import micropolisj.presentation.client.audio.ZoneGrownSound;
import micropolisj.presentation.client.budget.BudgetForm;
import micropolisj.presentation.client.chalk.ChalkPen;
import micropolisj.presentation.client.game.GameActions;
import micropolisj.presentation.client.game.MenuWindows;
import micropolisj.presentation.client.game.PlayerViewState;
import micropolisj.presentation.client.hint.Hints;
import micropolisj.presentation.client.history.PlayedHistory;
import micropolisj.presentation.client.history.TimeTravelRestore;
import micropolisj.presentation.client.keys.ContentKeys;
import micropolisj.presentation.client.keys.GameKeys;
import micropolisj.presentation.client.keys.MapDragKey;
import micropolisj.presentation.client.keys.ToolKeys;
import micropolisj.presentation.client.layout.WindowViews;
import micropolisj.presentation.client.loop.BudgetSoundListener;
import micropolisj.presentation.client.loop.FrameLimit;
import micropolisj.presentation.client.loop.IdlePause;
import micropolisj.presentation.client.loop.MotionTickListener;
import micropolisj.presentation.client.loop.PlayedCity;
import micropolisj.presentation.client.loop.PowerTickListener;
import micropolisj.presentation.client.loop.SimulationListener;
import micropolisj.presentation.client.loop.SimulationLoop;
import micropolisj.presentation.client.loop.WindowReactions;
import micropolisj.presentation.client.map.PlayerViewReport;
import micropolisj.presentation.client.map.TileAnimation;
import micropolisj.presentation.client.maplook.FireworkShow;
import micropolisj.presentation.client.maplook.ShownMode;
import micropolisj.presentation.client.maplook.effect.StepDownNotice;
import micropolisj.presentation.client.menu.MainMenu;
import micropolisj.presentation.client.menu.MenuCommands;
import micropolisj.presentation.client.menu.MenuState;
import micropolisj.presentation.client.menu.Restores;
import micropolisj.presentation.client.music.BackgroundMusic;
import micropolisj.presentation.client.music.CityDanger;
import micropolisj.presentation.client.music.MusicScene;
import micropolisj.presentation.client.notification.MessageLog;
import micropolisj.presentation.client.notification.NotificationBoard;
import micropolisj.presentation.client.notification.ShownSwitches;
import micropolisj.presentation.client.persistence.Autosave;
import micropolisj.presentation.client.persistence.AutosaveFolder;
import micropolisj.presentation.client.persistence.AutosaveRestore;
import micropolisj.presentation.client.persistence.CityFileNames;
import micropolisj.presentation.client.persistence.CityFiles;
import micropolisj.presentation.client.persistence.CityMemories;
import micropolisj.presentation.client.persistence.CityOrigin;
import micropolisj.presentation.client.persistence.CityReader;
import micropolisj.presentation.client.persistence.PlayerFolder;
import micropolisj.presentation.client.persistence.ScenarioStarts;
import micropolisj.presentation.client.persistence.UnsavedChanges;
import micropolisj.presentation.client.photo.PhotoSaving;
import micropolisj.presentation.client.power.BatterySaving;
import micropolisj.presentation.client.power.PolledPowerSource;
import micropolisj.presentation.client.prompt.DialogDestructionPrompts;
import micropolisj.presentation.client.prompt.DialogReleasePrompts;
import micropolisj.presentation.client.prompt.ErrorReporter;
import micropolisj.presentation.client.query.QueryTarget;
import micropolisj.presentation.client.query.ZoneAnswer;
import micropolisj.presentation.client.report.GameState;
import micropolisj.presentation.client.report.ProblemReport;
import micropolisj.presentation.client.report.SessionRecord;
import micropolisj.presentation.client.scenario.ScenarioAnnouncer;
import micropolisj.presentation.client.scenario.ScenarioVerdict;
import micropolisj.presentation.client.score.accepting.FixedMapOffers;
import micropolisj.presentation.client.score.announcing.ResultAnnouncer;
import micropolisj.presentation.client.score.keeping.KeptScores;
import micropolisj.presentation.client.score.keeping.KeptSeenRuns;
import micropolisj.presentation.client.score.keeping.RecordAtMark;
import micropolisj.presentation.client.score.keeping.ScoreKeeper;
import micropolisj.presentation.client.score.listing.HighscoreModel;
import micropolisj.presentation.client.score.recording.KeptMoves;
import micropolisj.presentation.client.score.recording.MoveRecorder;
import micropolisj.presentation.client.score.sector.BestCityWatch;
import micropolisj.presentation.client.secret.SecretFinder;
import micropolisj.presentation.client.secret.Secrets;
import micropolisj.presentation.client.setting.GameOptions;
import micropolisj.presentation.client.setting.LastCity;
import micropolisj.presentation.client.setting.MapLight;
import micropolisj.presentation.client.setting.RecentCities;
import micropolisj.presentation.client.setting.ScreenArea;
import micropolisj.presentation.client.setting.SettingsActions;
import micropolisj.presentation.client.setting.UserSettings;
import micropolisj.presentation.client.setting.WindowPlacement;
import micropolisj.presentation.client.status.StatusBarModel;
import micropolisj.presentation.client.text.HousingWording;
import micropolisj.presentation.client.text.ShownLanguage;
import micropolisj.presentation.client.tool.DemolitionCheck;
import micropolisj.presentation.client.tool.ToolController;
import micropolisj.presentation.client.tool.ToolFeedback;
import micropolisj.presentation.client.tool.ToolOutcome;
import micropolisj.presentation.client.tool.ToolReactions;
import micropolisj.presentation.client.tutorial.LessonEffects;
import micropolisj.presentation.client.tutorial.LessonRecorder;
import micropolisj.presentation.client.tutorial.Tutorial;
import micropolisj.presentation.client.tutorial.TutorialCities;
import micropolisj.presentation.client.tutorial.TutorialReports;
import micropolisj.presentation.client.tutorial.lesson.LessonCatalog;
import micropolisj.presentation.client.update.StartupUpdates;
import micropolisj.presentation.client.update.UpdateCheck;
import micropolisj.presentation.compose.Appearance;
import micropolisj.presentation.compose.demand.DemandGaugePanel;
import micropolisj.presentation.compose.dialog.DialogHost;
import micropolisj.presentation.compose.file.PictureFileChooser;
import micropolisj.presentation.compose.graph.GraphPanel;
import micropolisj.presentation.compose.map.CityMapPanel;
import micropolisj.presentation.compose.sidepanel.SidePanel;
import micropolisj.presentation.compose.sound.PlayedInterfaceAudio;
import micropolisj.presentation.compose.status.StatusBar;
import micropolisj.presentation.compose.timing.EventThreadScheduler;
import micropolisj.presentation.compose.tools.ToolPalettePanel;
import micropolisj.presentation.compose.window.GameWindow;
import micropolisj.presentation.compose.window.GameWindowParts;
import micropolisj.presentation.compose.window.ScreensKt;
import micropolisj.subsystem.audio.MixedSoundOutput;
import micropolisj.subsystem.audio.StreamingMusicOutput;
import micropolisj.subsystem.platform.DesktopBrowser;
import micropolisj.subsystem.platform.LogRecorder;
import micropolisj.subsystem.platform.PowerProbes;
import micropolisj.subsystem.platform.ScreenPresence;
import org.jspecify.annotations.Nullable;

/**
 * The main window: builds the parts of the user interface, lays them out in the window of the
 * Compose application ({@link GameWindow}) and connects them.
 */
@SuppressWarnings({"PMD.CouplingBetweenObjects", "PMD.ExcessiveImports", "PMD.TooManyMethods"})
public final class MainWindow implements CityListener, EarthquakeListener {

  private final UserSettings settings;
  private final float interfaceZoom;
  private final GameWindow application;
  private final CityMapPanel map;
  private final DemandGaugePanel demandGauge;
  private final MessageLog messages =
      new MessageLog(HousingWording.forCity(() -> getPlayed().getSettings()));
  private final StatusBarModel status = new StatusBarModel();
  private final NotificationBoard notificationBoard;
  private final GraphPanel graphs;
  private final SidePanel sidePanel;
  private final ComposePromptDialog promptDialog;
  private final ComposeUserPrompts prompts;
  private final DialogDestructionPrompts destructionPrompts;
  private final ToolPalettePanel palette;
  private final StatusBar statusBar;

  @Getter(AccessLevel.PRIVATE)
  private final SimulationLoop simulation;

  private final UnsavedChanges changes = new UnsavedChanges();
  private final MixedSoundOutput effects = new MixedSoundOutput();
  private final CitySounds sounds;
  private final MessageSounds news;
  private final CrowdReactions crowd;
  private final BackgroundMusic music;

  /** Lets the music and the ambience follow the settings, heard at once. */
  private final Consumer<GameOptions> background;

  private final IdlePause idle;
  private final PolledPowerSource power = powerSource();
  private final BatterySaving saving;
  private final ToolController tools;
  private final ToolOutcome strokes;
  private final MapControls controls;
  private final PlayerViewState playerView = new PlayerViewState();
  private final GameActions actions;
  private final ScenarioVerdict verdicts;
  private final ResultAnnouncer results;
  private final SettingsActions preferences;
  private final CityFiles files;
  private final MenuState menuState;
  private final MainMenu menu;
  private final WindowPlacement placement;
  private final CityViews views;
  private final Tutorial tutorial = new Tutorial();
  private final Secrets secrets;
  private final SecretFinder secretFinder;
  private final Autosave autosave;

  // the autosave and the highscores take turns, so no write overtakes another one
  private final Executor writer = backgroundThread();

  /** The highscores of the player, one list for the whole game. */
  private final KeptScores scores =
      new KeptScores(
          PlayerFolder.find(System.getProperties()), Clock.system(ZoneId.systemDefault()), writer);

  private final HighscoreWindow highscoreWindow =
      new HighscoreWindow(
          scores,
          OnlineLists.ofGame(scores, backgroundThread(), Clock.systemUTC()),
          OnlineViews.ofGame(Clock.system(ZoneId.systemDefault())));

  private final KeptSeenRuns seenRuns = new KeptSeenRuns(scores, EventQueue::invokeLater);

  private final PlayedHistory history;
  private final PlayedCity played;
  private final NewCityDialog newCity;
  private final TutorialCities tutorials;
  private final LessonEffects lessonEffects;
  private final TileAnimation tileAnimation = new TileAnimation();
  private final MoveRecorder recording = new MoveRecorder();
  private final KeptMoves keptMoves = new KeptMoves(recording, new SecureRandom()::nextLong);
  private final ShownSwitches switches;
  private final SessionRecord session = new SessionRecord(InstantSource.system());
  private final ShownLanguage language;

  /**
   * @param interfaceZoom how much text and controls are enlarged on top of what Java2D scales
   * @param application the application whose window this is, which shows it once it is laid out
   * @param cities creates the empty cities that are played, generated or loaded into
   * @param exit ends the program with the given status
   */
  public MainWindow(
      GameWindow application,
      UserSettings settings,
      float interfaceZoom,
      Supplier<City> cities,
      IntConsumer exit) {
    this.settings = settings;
    this.interfaceZoom = interfaceZoom;
    this.application = application;
    LogRecorder.install(session.getLog()::note);
    DialogHost dialogs = application.getDialogs();
    promptDialog = new ComposePromptDialog(dialogs, STRINGS, this::currentTheme, interfaceZoom);
    prompts = new ComposeUserPrompts(dialogs, promptDialog, this::currentTheme, interfaceZoom);
    destructionPrompts = new DialogDestructionPrompts(promptDialog);
    City first = cities.get();
    ErrorReporter errors = new ErrorReporter(prompts, () -> exit.accept(1), this::reportProblem);
    SuspendableScheduler timers = new SuspendableScheduler(new EventThreadScheduler(errors::guard));
    MapSource shown = tileAnimation.gate(first.getMapSource());
    map =
        new CityMapPanel(
            shown,
            settings.getOptions().zoom(),
            timers,
            settings.getOptions().theme(),
            interfaceZoom);
    graphs = CityViews.graphs(first, settings.getOptions().theme(), interfaceZoom);
    demandGauge = new DemandGaugePanel(settings.getOptions().theme(), interfaceZoom);
    notificationBoard =
        new NotificationBoard(
            shown,
            rule -> getPlayed().getSettings().has(rule),
            () -> getPlayed().getSettings().getOptions().mode());
    WindowViews windowViews = MiniMaps.forMap(shown, map.getState());
    sidePanel =
        new SidePanel(
            windowViews,
            messages,
            notificationBoard,
            settings.getOptions().theme(),
            interfaceZoom,
            Measures.ofPlayer(dialogs, question -> getSimulation().pausedUntil(question)));
    switches =
        new ShownSwitches(
            tileAnimation,
            messages,
            notificationBoard,
            windowViews.getMiniMap(),
            sidePanel.getScenarioCard(),
            sidePanel.getBestCity());
    CityViews.showBeside(sidePanel, windowViews.getMiniMap(), first);
    results =
        new ResultAnnouncer(
            notificationBoard,
            messages,
            scores,
            () -> CityViews.watchedRun(getPlayed(), status),
            this::showHighscores,
            EventQueue::invokeLater);
    views =
        new CityViews(
            map.getState(),
            windowViews.getMiniMap(),
            sidePanel,
            demandGauge,
            graphs.getBoard(),
            notificationBoard,
            messages,
            status,
            tileAnimation,
            tutorial,
            Hints.watching(
                settings, notificationBoard, messages, tutorial, CityViews.watched(first)),
            CityViews.previews(
                this::getPlayed,
                settings,
                map.getState(),
                backgroundThread(),
                EventQueue::invokeLater),
            new ScoreKeeper(
                scores,
                Clock.system(ZoneId.systemDefault()),
                new RecordAtMark(scores, recording::getRecord).andThen(results),
                new BestCityWatch(
                    task -> scores.whenRead(task, EventQueue::invokeLater),
                    messages,
                    sidePanel.getBestCity())));
    language =
        new ShownLanguage(
            application::showLanguage,
            List.of(messages::textsChanged, notificationBoard::languageChanged, this::retext));

    history =
        new PlayedHistory(
            this::getPlayed, () -> settings.getOptions().checkpoint(), recording::note, keptMoves);
    autosave =
        new Autosave(
            () -> AutosaveFolder.ofPlayer(System.getProperties()),
            InstantSource.system(),
            writer,
            () -> getPlayed().getStorage(),
            history::snapshot,
            () -> seenRuns.savingElsewhere(getPlayed().getRun()),
            () -> settings.getOptions().autosave());
    idle =
        new IdlePause(
            timers,
            map.getState().getMotion()::setBlinking,
            () -> settings.getOptions().pauseInBackground(),
            () -> getPlayed().getSettings().getOptions().simSpeed(),
            status::showSpeed,
            map.getState().getEffects()::showWatching);
    sounds =
        new CitySounds(
            effects,
            new SoundChoices(
                () -> settings.getOptions().sound(),
                () -> settings.getOptions().toolSounds(),
                () -> settings.getOptions().effectsVolume(),
                () -> SoundSet.forCity(getPlayed().getSettings().getOptions())),
            this::isOnScreen,
            new SoundStage(map.getState().getView()::getVisibleTiles),
            new SoundRepeats(
                new SoundPacing(() -> System.nanoTime() / 1_000_000),
                new SoundVariants(SoundSet::files, new SplittableRandom())));
    simulation =
        new SimulationLoop(
            timers,
            () -> getPlayed().getSimulation(),
            () -> getPlayed().getSettings(),
            new PowerTickListener(
                power::askIfDue,
                idle::isWatched,
                new MotionTickListener(
                    map.getState().getMotion(),
                    new BudgetSoundListener(
                        new BudgetSounds(sounds, () -> getPlayed().getBudget()), loopListener()))));
    saving =
        BatterySaving.following(
            power,
            () -> settings.getOptions().batterySaver(),
            List.of(
                new FrameLimit(simulation)::limit,
                idle::saveBattery,
                status::showBatterySaving,
                map.getState().getEffects()::showBatterySaving,
                on ->
                    map.getState()
                        .setInterpolationMode(
                            BatterySaving.interpolation(
                                settings.getOptions().interpolation(), on))));
    played = new PlayedCity(first, simulation, this, this, this::showCity, this::showName);
    secrets = new Secrets(settings, this::announceSecret);
    secretFinder =
        new SecretFinder(
            secrets::found, recording.notingKeyword(() -> getPlayed().getFundCheat().run()));
    crowd =
        new CrowdReactions(
            sounds,
            () ->
                CityMood.reading(
                    getPlayed().getEvaluation(),
                    getPlayed().getSimulation().time().getCityTime(),
                    getPlayed().getBudget().getCityTax()));
    strokes =
        new ToolOutcome(
            () -> getPlayed().getToolTarget(),
            () -> getPlayed().getCityMap(),
            TutorialReports.following(toolFeedback(), views.tutorial()),
            session.getActions()::note,
            stroke ->
                new DemolitionCheck(this::getPlayed)
                    .warningFor(stroke, settings.getOptions().undo()),
            recording::note);
    tools =
        new ToolController(
            map.getState().getTools(),
            () -> getPlayed().getToolTarget(),
            strokes,
            new ChalkPen(map.getState().getChalk()));
    controls =
        new MapControls(
            map.getState(),
            tools,
            settings,
            () -> getPlayed().getSettings().getOptions().autoGo(),
            timers,
            tool -> tool.getRule().map(getPlayed().getSettings().getOptions()::has).orElse(true),
            this::choosePieTool);
    controls.showOptions();
    actions =
        new GameActions(
            () -> getPlayed().getSettings(),
            () -> getPlayed().getDisasters(),
            changes,
            simulation,
            settings,
            message -> messages.appendCityMessage(message, null),
            destructionPrompts,
            recording::note);
    lessonEffects = LessonEffects.follow(tutorial, settings::getOptions, this::showEffects);
    music =
        BackgroundMusic.forGame(
            new StreamingMusicOutput(EventQueue::invokeLater),
            new EventThreadScheduler(errors::guard),
            idle,
            () ->
                MusicScene.showing(
                    getPlayed().getEvaluation(),
                    getPlayed().getSettings(),
                    getPlayed().getPopulation().getAsInt(),
                    lessonEffects.shownIn(settings.getOptions()),
                    new CityDanger(
                        getPlayed().getMapSource(), getPlayed().getDisasters()::getFloodCnt)));
    news = MessageSounds.forGame(sounds, EventQueue::invokeLater, music::makeRoomFor);
    background =
        ((Consumer<GameOptions>) music::apply)
            .andThen(
                Ambience.forGame(
                        effects.getAmbience(),
                        new EventThreadScheduler(errors::guard),
                        map.getState().getView(),
                        idle,
                        simulation,
                        () ->
                            new AmbienceScene(
                                getPlayed().getMapSource(),
                                getPlayed().getSettings().getOptions().mode(),
                                MapLight.chosenIn(lessonEffects.shownIn(settings.getOptions())),
                                saving.isActive()))
                    ::apply);
    preferences =
        new SettingsActions(
            settings,
            new SwingSettingsSurface(
                () -> getPlayed().getSettings(),
                map.getState(),
                controls.getZoom(),
                lessonEffects::lightChosen),
            this::reloadOptions);
    RecentCities recent = new RecentCities(settings, this::showRecentCities);
    files =
        new CityFiles(
            played,
            prompts,
            simulation,
            changes,
            new CityMemories(recent, history, seenRuns),
            autosave,
            cities,
            new ScenarioStarts(
                () -> ScenarioDialog.choose(dialogs, this::currentTheme, interfaceZoom),
                new SecureRandom()::nextLong),
            new ScenarioAnnouncer(
                () -> settings.getOptions().announceScenario(), messages::append));
    menuState =
        new MenuState(
            getPlayed().getSettings().getOptions(),
            map.getState().getChalk(),
            sidePanel.getViews());
    menu =
        new MainMenu(
            actions,
            preferences,
            files,
            new Restores(
                new AutosaveRestore(
                    files,
                    autosave,
                    new CityReader(cities, seenRuns),
                    prompts,
                    simulation,
                    changes,
                    history),
                new TimeTravelRestore(
                    history,
                    played,
                    view -> chooseMoment(dialogs, currentTheme(), interfaceZoom, view),
                    destructionPrompts,
                    simulation,
                    changes)),
            recent,
            controls.getZoom(),
            openedWindows(),
            strokes,
            menuState,
            new MenuCommands(errors, session.getActions()::note));

    palette = new ToolPalettePanel(this::useTool, currentTheme(), interfaceZoom);
    statusBar =
        new StatusBar(
            status,
            () -> errors.guard(() -> actions.viewBudget(budgetWindow()::view)),
            speed -> errors.guard(() -> chooseSpeed(speed)),
            light -> errors.guard(() -> preferences.chooseLight(light)),
            currentTheme(),
            interfaceZoom);
    tutorials =
        new TutorialCities(
            cities,
            files::mayDiscard,
            city -> files.started(city, CityOrigin.unnamed()),
            tutorial,
            map.getState().getView(),
            map.getState()::takeFocus);
    newCity =
        new NewCityDialog(
            dialogs,
            settings,
            cities,
            files,
            preferences,
            () ->
                showSettingsDialog(
                    dialogs,
                    preferences.currentOptions(),
                    interfaceZoom,
                    GameMode.CLASSIC,
                    background,
                    volume -> {},
                    highscoreWindow.removalOfAll(promptDialog),
                    preferences::apply),
            interfaceZoom,
            application.getTitleScreen(),
            saving::isActive,
            tutorials,
            new MapMadeSound(sounds, () -> settings.getOptions().newCityMode()),
            new FixedMapOffers(Clock.systemUTC(), scores, EventQueue::invokeLater));
    verdicts =
        new ScenarioVerdict(
            actions::setSpeed,
            () -> simulation.pausedUntil(() -> newCity.showAfterGame(results.announceLoss())));
    placement = new WindowPlacement(settings, ScreensKt::usableScreens);

    // start things up
    played.start();
    views.showStatus(first);
    reloadOptions();
    simulation.start();
    buildLayout(errors);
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

  private void announceSecret(String announcement) {
    messages.append(announcement);
    menuState.showSecrets(true);
  }

  // a daemon, so that it never keeps the game running; an interrupted write damages nothing
  @SuppressWarnings("PMD.DoNotUseThreads") // files and programs must stay off the event thread
  private static Executor backgroundThread() {
    return Executors.newSingleThreadExecutor(Thread.ofPlatform().daemon().factory());
  }

  /** Lays out the parts in the window, which then shows. */
  private void buildLayout(ErrorReporter errors) {
    application
        .getDialogs()
        .setAudio(
            new PlayedInterfaceAudio(
                new InterfaceSounds(
                    sounds,
                    () -> settings.getOptions().interfaceSounds(),
                    () -> System.nanoTime() / 1_000_000)));
    // the displays of the status panel are shortcuts, as in the original game
    demandGauge.onActivate(() -> errors.guard(sidePanel::showEvaluation));
    files.markSaved();
    placeWindow();
    showRecentCities();
    LessonRecorder.follow(tutorial, settings.getLessons(), menuState::showFinishedLessons);
    map.getState().getEffects().setStepDownListener(new StepDownNotice(messages::append));
    map.getState()
        .setGrowthListener(new ZoneGrownSound(sounds, () -> System.nanoTime() / 1_000_000));
    views.previews().connect(tools, strokes);
    PhotoSaving.connect(
        sidePanel.getViews().getPhoto(),
        map.photos(),
        status::getPhotoCaption,
        prompts,
        new PictureFileChooser(),
        simulation,
        backgroundThread(),
        EventQueue::invokeLater);
    GameKeys keys = gameKeys(errors);
    MapDragKey drag = new MapDragKey(map.getState()::isPointerInside);
    controls.connect(drag::isHeld, errors::guard);
    application.layOut(
        new GameWindowParts(
            demandGauge,
            statusBar,
            palette,
            map,
            graphs,
            sidePanel,
            keys,
            drag,
            menu,
            views.tutorial()),
        windowEvents(keys, drag));
    PlayerViewReport.start(map.getState().getView(), playerView);
    TutorialReports.watch(views.tutorial(), map.getState().getView(), sidePanel.getViews());
  }

  private static PolledPowerSource powerSource() {
    return new PolledPowerSource(
        PowerProbes.forSystem(System.getProperty("os.name")),
        InstantSource.system(),
        backgroundThread(),
        EventQueue::invokeLater);
  }

  private void checkForUpdatesAtStart() {
    run(
        new StartupUpdates(
            JavaPreferenceStore.ofPlayer(),
            Clock.systemUTC(),
            () -> settings.getOptions().updateCheck(),
            UpdateCheck.ofGame()),
        new DialogReleasePrompts(spec -> simulation.pausedUntil(() -> promptDialog.ask(spec))),
        allow -> preferences.apply(preferences.currentOptions().withUpdateCheck(allow)),
        backgroundThread(),
        EventQueue::invokeLater,
        result ->
            notificationBoard.announceRelease(
                result.version(), result.address(), new DesktopBrowser()::open));
  }

  private WindowReactions windowEvents(GameKeys keys, MapDragKey drag) {
    return new WindowReactions(
        () -> {
          new LastCity(settings, files::openRecent)
              .resumeOr(() -> doNewCity(true))
              .thenAccept(music::begin);
          checkForUpdatesAtStart();
          new ScreenPresence(idle::followSession, idle::followScreen).listen(backgroundThread());
        },
        files::mayDiscard,
        this::closeWindow,
        () -> {
          keys.releaseAll();
          drag.reset();
          // an autosave may have been written while the window was in the background
          showAvailableRestores();
        },
        () -> placement.track(application.getArea().bounds(), application.getArea().isMaximized()),
        idle);
  }

  private GameKeys gameKeys(ErrorReporter errors) {
    ContentKeys content =
        new ContentKeys(
            controls.getZoom()::step,
            () -> {
              sounds.stopAll();
              if (!tools.cancelStroke()) {
                notificationBoard.dismiss();
              }
            },
            () -> actions.chooseSpeed(Speed.PAUSED),
            speed -> errors.guard(() -> actions.chooseSpeed(speed)));
    return new GameKeys(new ToolKeys(palette), content, secretFinder);
  }

  private void choosePieTool(MicropolisTool tool) {
    palette.select(tool);
  }

  private void useTool(@Nullable MicropolisTool tool) {
    tools.setTool(tool);
    sounds.playTool(tool);
    playerView.selectTool(tool);
    // the cursor takes the shape and the color of the new tool at once
    controls.getCursor().show();
  }

  private void showHighscores(HighscoreModel model) {
    getSimulation()
        .pausedUntil(() ->
            highscoreWindow.show(
                application.getDialogs(),
                preferences.currentTheme(),
                interfaceZoom,
                model,
                promptDialog,
                settings));
  }

  /** Shows the dialog to start a new city or load a saved one. */
  public void doNewCity(boolean firstTime) {
    simulation.pausedUntil(() -> newCity.show(!firstTime));
  }

  /** Stores the placement of the window and closes it, which ends the game. */
  private void closeWindow() {
    placement.persist(application.getArea().bounds(), application.getArea().isMaximized());
    music.close();
    scores.finish();
    application.close();
  }

  /**
   * Places the window where it was in the previous session, or on the first start and when that
   * place is gone, maximized (WindowPlacement).
   */
  private void placeWindow() {
    ScreenArea opening = placement.opening();
    application.getArea().placeAt(opening);
    // restoring a maximized window returns to these bounds instead of the full-screen size
    placement.setNormalBounds(opening);
    if (placement.opensMaximized()) {
      application.getArea().maximize();
    }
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
      messages.appendCityMessage(message, loc);
      int cityTime = getPlayed().getSimulation().time().getCityTime();
      notificationBoard.cityMessage(message, loc, cityTime);
      news.received(message, loc, cityTime);
      crowd.received(message);
      controls.follow(loc);
      if (FireworkShow.celebrates(message)) {
        map.getState().celebrate();
      }
    }
    verdicts.received(message);
    music.received(message);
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
    news.engineSound(sound, loc, getPlayed().getSimulation().time().getCityTime());
  }

  private void showAvailableRestores() {
    menuState.showAutosaves(autosave.hasSaves());
    menuState.showTimeTravel(settings.getOptions().checkpoint());
  }

  @Override
  public void disasterStarting() {
    history.disasterStarting();
    showAvailableRestores();
  }

  private void showRecentCities() {
    menuState.showRecentCities(settings.getRecentCities());
  }

  private void reloadOptions() {
    language.update();
    map.getState().setGraphics(ShownMode.graphicsOf(getPlayed().getSettings().getOptions()));
    map.getState().setTuning(getPlayed().getSettings().getTuning());
    palette.offer(getPlayed().getSettings().getOptions());
    notificationBoard.modeChanged();
    views.previews().optionsChanged();
    views.miniMap().setMode(getPlayed().getSettings().getOptions().mode());
    messages.textsChanged();
    showEffects();
    showAvailableRestores();
    switches.show(settings.getOptions());
    background.accept(settings.getOptions());
    menuState.showOptions(
        getPlayed().getSettings().getOptions(),
        settings.getOptions(),
        settings.getOptions().interpolation());
    menuState.showSecrets(secrets.isAnyFound());
    Appearance.apply(
        preferences.currentTheme(),
        interfaceZoom,
        application.getAppearance(),
        statusBar,
        demandGauge,
        palette,
        sidePanel,
        graphs,
        map);
    saving.apply();
    status.showCityClassProgress(settings.getOptions().cityClassProgress());
    status.showWind(getPlayed().getSettings().getOptions());
    idle.update();
  }

  /** Shows the effects and the light of the map, which a lesson of the tutorial may decide on. */
  private void showEffects() {
    GameOptions shown = lessonEffects.shownIn(settings.getOptions());
    GameMode mode = getPlayed().getSettings().getOptions().mode();
    map.getState().getEffects().showOptions(shown.effectsOn(), shown.reducedMotion(), mode);
    status.showLight(MapLight.chosenIn(shown), mode == GameMode.MODERN);
  }

  private BudgetWindow budgetWindow() {
    return new BudgetWindow(
        simulation,
        application.getDialogs(),
        () ->
            BudgetForm.from(
                recording.noting(getPlayed().getBudget()),
                getPlayed().getBudgetNumbers(),
                getPlayed().getSettings()),
        this::currentTheme,
        interfaceZoom,
        views.tutorial(),
        crowd);
  }

  private CompletionStage<Unit> reportProblem(String stackTrace) {
    Supplier<byte[]> city = () -> getPlayed().getStorage().toBytes();
    GameState state =
        new GameState(
            application.describeDisplay(),
            settings.getOptions(),
            played.describe(),
            messages.lines());
    ProblemReport report =
        ProblemReport.ofPlayer(stackTrace, session, state, city, new DesktopBrowser()::open);
    return simulation.pausedUntil(
        () -> showProblemReport(application, currentTheme(), interfaceZoom, report));
  }

  /** Shows a city that replaced the one played before. */
  private void showCity(City city) {
    strokes.forgetStrokes();
    news.cityReplaced();
    crowd.cityReplaced();
    views.show(city);
    recording.follow(
        city.getCityEvents(),
        city.getRun(),
        city.getSettings(),
        city.getSimulation().time(),
        city.getEvaluation().getScenario());
    reloadOptions();
  }

  /** Formats the texts of the status bar and the title anew, for another language. */
  private void retext() {
    views.showStatus(getPlayed());
    showName(Optional.of(status.getCityName()).filter(name -> !name.isEmpty()));
  }

  private void showName(Optional<String> cityName) {
    application.showTitle(CityFileNames.caption(cityName));
    status.showName(cityName);
  }

  private SimulationListener loopListener() {
    return new SimulationListener() {

      @Override
      public void budgetDue() {
        tools.whenIdle(budgetWindow()::showDue);
      }

      @Override
      public void stepped() {
        views.showCensus(getPlayed());
        changes.simulationStepped();
        autosave.cityChanged();
        history.stepped();
        crowd.stepped();
      }

      @Override
      public void shake(int step) {
        map.getState().getMotion().shake(step);
      }
    };
  }

  private ZoneAnswer zoneAnswerAt(int x, int y) {
    City city = getPlayed();
    return forZone(x, y, city.getZoneQuery().statusAt(x, y), settings.getOptions())
        .withDistrict(atTile(city.getMapSource(), city.getSettings().getOptions().mode(), x, y));
  }

  private ToolFeedback toolFeedback() {
    // the map tells a screen reader what a query would find under the keyboard cursor
    map.getState().setZoneAnswers(this::zoneAnswerAt);
    map.getState().setRoadlessZones(() -> getPlayed().getZoneQuery().zonesWithoutRoad());
    QueryTarget queries =
        new QueryTarget(
            () -> getPlayed().getCityMap(),
            () -> getPlayed().getSettings().has(CityRule.CITY_HALLS),
            this::zoneAnswerAt,
            map.getState().getQuery(),
            sidePanel.getViews()::showEvaluation);
    BuildSounds building = new BuildSounds(sounds);
    BuildingVoices voices =
        new BuildingVoices(sounds, new SplittableRandom(), () -> System.nanoTime() / 1_000_000);
    return new ToolReactions(
        warning -> simulation.pausedUntil(() -> destructionPrompts.confirmDemolition(warning)),
        (x, y) -> {
          queries.queried(x, y);
          secretFinder.queried(x, y);
          voices.queried(
              getPlayed().getCityMap().getTile(x, y),
              new CityLocation(x, y),
              map.getState().hasBirdAt(x, y));
        },
        () -> {
          changes.playerActed();
          autosave.cityChanged();
        },
        message -> messages.appendCityMessage(message, null),
        this::citySound,
        building::built,
        building::dragged,
        (tool, area) -> map.getState().toolApplied(tool, area),
        () -> map.getState().getQuery().playerActed());
  }

  private MenuWindows openedWindows() {
    return new MenuWindows() {
      @Override
      public void newCity() {
        doNewCity(false);
      }

      @Override
      public void settings() {
        simulation.pausedUntil(() ->
            showSettingsDialog(
                application.getDialogs(),
                preferences.currentOptions(),
                interfaceZoom,
                getPlayed().getSettings().getOptions().mode(),
                background,
                sounds::playSample,
                highscoreWindow.removalOfAll(promptDialog),
                preferences::apply));
      }

      @Override
      public CompletionStage<Boolean> tutorial(String lessonKey) {
        return tutorials.load(LessonCatalog.named(lessonKey));
      }

      @Override
      public void rules() {
        simulation.pausedUntil(() ->
            showRulesDialog(
                application.getDialogs(),
                preferences.currentTheme(),
                interfaceZoom,
                getPlayed().getSettings().getOptions().rules(),
                actions.getModes()::applyRules));
      }

      @Override
      public void goals() {
        simulation.pausedUntil(() ->
            showGoalsDialog(
                application.getDialogs(),
                preferences.currentTheme(),
                interfaceZoom,
                CityViews.goals(getPlayed()),
                actions.getModes()::switchGoal));
      }

      @Override
      public void highscores() {
        showHighscores(
            highscoreWindow.modelOf(
                getPlayed().getRun(), getPlayed().getEvaluation(), EventQueue::invokeLater));
      }

      @Override
      public void manual() {
        simulation.pausedUntil(
            () -> openManual(new DesktopBrowser()::open, prompts, Locale.getDefault()));
      }

      @Override
      public void checkForUpdates() {
        check(
            UpdateCheck.ofGame(),
            backgroundThread(),
            EventQueue::invokeLater,
            result ->
                simulation.pausedUntil(() ->
                    announce(
                        result,
                        new DialogReleasePrompts(promptDialog),
                        prompts,
                        new DesktopBrowser()::open)));
      }

      @Override
      public void budget() {
        actions.viewBudget(budgetWindow()::view);
      }

      @Override
      public void about() {
        simulation.pausedUntil(() ->
            showAboutDialog(
                application.getDialogs(),
                preferences.currentTheme(),
                interfaceZoom,
                new DesktopBrowser()::open));
      }

      @Override
      public void reportProblem() {
        MainWindow.this.reportProblem("");
      }

      @Override
      public void secrets() {
        simulation.pausedUntil(
            () -> prompts.showInformation(STRINGS.getString("secrets.title"), secrets.list()));
      }

      @Override
      public void exit() {
        application.requestClose();
      }
    };
  }
}
