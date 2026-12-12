package micropolisj.gui;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.JScrollPane;
import micropolisj.engine.Micropolis;
import micropolisj.engine.MicropolisMessage;

/** The parts of a running game without its windows. */
@SuppressWarnings("PMD.AvoidFieldNameMatchingMethodName") // the fake holds what it answers
class GameFixture implements CityFiles.Game, SimulationLoop.Listener {
  Micropolis city = new Micropolis(new Random(1));
  String shownCaption = "";
  final List<MicropolisMessage> messages = new ArrayList<>();
  final FakePrompts prompts = new FakePrompts();
  final FakeDestructionPrompts destruction = new FakeDestructionPrompts();
  final FakeScheduler scheduler = new FakeScheduler();
  final MutableClock clock = new MutableClock();
  final UnsavedChanges changes = new UnsavedChanges();
  final UserSettings settings = new UserSettings(new FakePreferenceStore());
  final SimulationLoop simulation = new SimulationLoop(scheduler, () -> city, this);
  final MicropolisDrawingArea map = new MicropolisDrawingArea(city);
  final ZoomController zoom = new ZoomController(map, new JScrollPane(map), settings);
  final RecentCities recent = new RecentCities(settings, () -> {});
  final List<Runnable> autosaveWrites = new ArrayList<>();
  Path autosaveDirectory = Path.of("target", "no-autosaves");
  final Autosave autosave =
      new Autosave(
          () -> new AutosaveFolder(autosaveDirectory),
          clock,
          autosaveWrites::add,
          () -> city,
          () -> settings.options().autosave());
  final CityFiles files =
      new CityFiles(
          this,
          prompts,
          simulation,
          changes,
          recent,
          autosave,
          () -> new Micropolis(new Random(2)));
  final AutosaveRestore restore =
      new AutosaveRestore(
          files,
          autosave,
          new CityReader(() -> new Micropolis(new Random(3))),
          prompts,
          simulation,
          changes);
  final GameActions actions =
      new GameActions(() -> city, changes, simulation, settings, messages::add, destruction);
  final SettingsActions preferences =
      new SettingsActions(() -> city, settings, map, zoom, () -> {});

  @Override
  public Micropolis city() {
    return city;
  }

  @Override
  public void play(Micropolis newCity) {
    city = newCity;
  }

  @Override
  public void captionChanged(String newCaption) {
    shownCaption = newCaption;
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
