package micropolisj.presentation.window;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import javax.swing.JScrollPane;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.foundation.timing.FakeScheduler;
import micropolisj.gameplay.City;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.presentation.client.game.GameActions;
import micropolisj.presentation.client.loop.SimulationListener;
import micropolisj.presentation.client.loop.SimulationLoop;
import micropolisj.presentation.client.persistence.AutosaveRestore;
import micropolisj.presentation.client.persistence.CityFileNames;
import micropolisj.presentation.client.persistence.CityFiles;
import micropolisj.presentation.client.persistence.CityHost;
import micropolisj.presentation.client.persistence.CityReader;
import micropolisj.presentation.client.persistence.UnsavedChanges;
import micropolisj.presentation.client.prompt.FakePrompts;
import micropolisj.presentation.client.setting.RecentCities;
import micropolisj.presentation.client.setting.UserSettings;
import micropolisj.presentation.views.prompt.FakeDestructionPrompts;
import micropolisj.presentation.views.setting.InMemorySettings;
import micropolisj.subsystem.render.MicropolisDrawingArea;
import micropolisj.testing.CityMaps;

/** The parts of a running game without its windows. */
@Getter
public final class GameFixture implements CityHost, SimulationListener {
  @Getter(AccessLevel.NONE)
  private City current = new City(new Random(1));

  private String shownCaption = "";
  private final List<MicropolisMessage> messages = new ArrayList<>();
  private final FakePrompts prompts = new FakePrompts();
  private final FakeDestructionPrompts destruction = new FakeDestructionPrompts();
  private final FakeScheduler scheduler = new FakeScheduler();
  private final UnsavedChanges changes = new UnsavedChanges();
  private final UserSettings settings = InMemorySettings.create();
  private final SimulationLoop simulation =
      new SimulationLoop(scheduler, () -> city().getSimulation(), () -> city().getSettings(), this);
  private final MicropolisDrawingArea map = CityMaps.drawingArea(current);
  private final ZoomController zoom = new ZoomController(map, new JScrollPane(map), settings);
  private final RecentCities recent = new RecentCities(settings, () -> {});
  private final AutosaveFixture autosaving =
      new AutosaveFixture(() -> city().getStorage(), settings);
  private final CityFiles files =
      new CityFiles(
          this,
          prompts,
          simulation,
          changes,
          recent,
          autosaving.getAutosave(),
          () -> new City(new Random(2)),
          // the scenario list is opened by its own tests, not through this fixture
          Optional::empty);
  private final AutosaveRestore restore =
      new AutosaveRestore(
          files,
          autosaving.getAutosave(),
          new CityReader(() -> new City(new Random(3))),
          prompts,
          simulation,
          changes);
  private final GameActions actions =
      new GameActions(
          () -> city().getSettings(),
          () -> city().getDisasters(),
          changes,
          simulation,
          settings,
          messages::add,
          destruction);

  void setAutosaveDirectory(Path directory) {
    autosaving.setDirectory(directory);
  }

  @Override
  public City city() {
    return current;
  }

  @Override
  public void play(City newCity) {
    current = newCity;
  }

  @Override
  public void named(Optional<String> cityName) {
    shownCaption = CityFileNames.caption(cityName);
  }

  @Override
  public void budgetDue() {
    // nothing to do
  }

  @Override
  public void stepped() {
    // nothing to do
  }

  @Override
  public void shake(int step) {
    // nothing to do
  }
}
