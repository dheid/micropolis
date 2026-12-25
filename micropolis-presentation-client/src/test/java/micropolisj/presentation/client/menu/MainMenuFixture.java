package micropolisj.presentation.client.menu;

import static java.util.concurrent.CompletableFuture.completedStage;

import java.nio.file.Path;
import java.time.InstantSource;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import lombok.Getter;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.chalk.ChalkBoard;
import micropolisj.presentation.client.game.GameActions;
import micropolisj.presentation.client.map.MapView;
import micropolisj.presentation.client.map.MapZoom;
import micropolisj.presentation.client.persistence.Autosave;
import micropolisj.presentation.client.persistence.AutosaveFolder;
import micropolisj.presentation.client.persistence.AutosaveRestore;
import micropolisj.presentation.client.persistence.CityFiles;
import micropolisj.presentation.client.persistence.CityMemories;
import micropolisj.presentation.client.persistence.CityReader;
import micropolisj.presentation.client.persistence.NoSeenRuns;
import micropolisj.presentation.client.persistence.UnsavedChanges;
import micropolisj.presentation.client.prompt.ErrorReporter;
import micropolisj.presentation.client.prompt.FakePrompts;
import micropolisj.presentation.client.scenario.ScenarioAnnouncer;
import micropolisj.presentation.client.setting.FakePreferenceStore;
import micropolisj.presentation.client.setting.RecentCities;
import micropolisj.presentation.client.setting.SettingsActions;
import micropolisj.presentation.client.setting.UserSettings;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.presentation.client.tool.ToolOutcome;

/** The main menu of a game without windows. */
@Getter
final class MainMenuFixture {
  private final City city = new City(new Random(1));
  private final UnsavedChanges changes = new UnsavedChanges();
  private final FakePrompts prompts = new FakePrompts();
  private final RecordingMenuWindows windows = new RecordingMenuWindows();
  private final UserSettings settings = new UserSettings(new FakePreferenceStore());
  private final ChalkBoard chalk = new ChalkBoard();
  private final ShownWindow screen = new ShownWindow(city.getMapSource());
  private final MenuState state =
      new MenuState(city.getSettings().getOptions(), chalk, screen.getViews());
  private final List<String> chosen = new ArrayList<>();
  private final ToolOutcome strokes;
  private final SingleCityHost host = new SingleCityHost(city);
  private final MainMenu menu;

  MainMenuFixture(Path autosaves) {
    IdleSimulation simulation = new IdleSimulation();
    strokes =
        new ToolOutcome(
            city::getToolTarget,
            city::getCityMap,
            new SilentToolFeedback(),
            chosen::add,
            SilentToolFeedback::nothingToWarnOf,
            move -> {});
    RecentCities recent =
        new RecentCities(settings, () -> state.showRecentCities(settings.getRecentCities()));
    Autosave autosave =
        new Autosave(
            () -> new AutosaveFolder(autosaves),
            InstantSource.system(),
            Runnable::run,
            city::getStorage,
            () -> cityFile -> {},
            () -> () -> {},
            () -> true);
    CityFiles files =
        new CityFiles(
            host,
            prompts,
            simulation,
            changes,
            new CityMemories(recent, TimelineFixtures.store(host), new NoSeenRuns()),
            autosave,
            () -> new City(new Random(2)),
            NoScenarios.starts(),
            new ScenarioAnnouncer(() -> true, message -> {}));
    menu =
        new MainMenu(
            new GameActions(
                city::getSettings,
                city::getDisasters,
                changes,
                simulation,
                settings,
                message -> {},
                new AlwaysConfirmed(),
                move -> {}),
            new SettingsActions(settings, new NoSettingsSurface(), () -> {}),
            files,
            new Restores(
                new AutosaveRestore(
                    files,
                    autosave,
                    new CityReader(() -> new City(new Random(3)), new NoSeenRuns()),
                    prompts,
                    simulation,
                    changes,
                    TimelineFixtures.store(host)),
                TimelineFixtures.restore(host, simulation, changes)),
            recent,
            new MapZoom(new MapView(120, 100, 16), settings),
            windows,
            strokes,
            state,
            new MenuCommands(
                new ErrorReporter(prompts, () -> {}, trace -> completedStage(null)), chosen::add));
  }

  /** The menu with the given bundle key, as the bar shows it now. */
  MenuGroup group(String key) {
    String label = GuiStrings.STRINGS.getString(key);
    return menu.menus().stream()
        .filter(group -> group.label().equals(label))
        .findFirst()
        .orElseThrow(() -> new AssertionError(key));
  }

  /** The command with the given bundle key in the menu with the other key. */
  MenuCommand command(String groupKey, String key) {
    String label = GuiStrings.STRINGS.getString(key);
    List<MenuEntry> entries = new ArrayList<>(group(groupKey).entries());
    return entries.stream()
        .filter(MenuCommand.class::isInstance)
        .map(MenuCommand.class::cast)
        .filter(command -> command.label().equals(label))
        .findFirst()
        .orElseThrow(() -> new AssertionError(key));
  }
}
