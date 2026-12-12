package micropolisj.gui;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.JScrollPane;
import micropolisj.engine.Micropolis;
import micropolisj.engine.event.MicropolisMessage;
import micropolisj.gui.persistence.Autosave;
import micropolisj.gui.persistence.AutosaveFolder;
import micropolisj.gui.persistence.CityReader;
import micropolisj.gui.persistence.MutableClock;
import micropolisj.gui.platform.FakeScheduler;
import micropolisj.gui.prompt.FakeDestructionPrompts;
import micropolisj.gui.prompt.FakePrompts;
import micropolisj.gui.render.MicropolisDrawingArea;
import micropolisj.gui.setting.InMemorySettings;
import micropolisj.gui.setting.UserSettings;

/** The parts of a running game without its windows. */
@SuppressWarnings("PMD.AvoidFieldNameMatchingMethodName") // the fake holds what it answers
public class GameFixture implements CityFiles.Game, SimulationLoop.Listener {
  public Micropolis city = new Micropolis(new Random(1));
  public String shownCaption = "";
  public final List<MicropolisMessage> messages = new ArrayList<>();
  public final FakePrompts prompts = new FakePrompts();
  public final FakeDestructionPrompts destruction = new FakeDestructionPrompts();
  final FakeScheduler scheduler = new FakeScheduler();
  final MutableClock clock = new MutableClock();
  public final UnsavedChanges changes = new UnsavedChanges();
  public final UserSettings settings = InMemorySettings.create();
  public final SimulationLoop simulation = new SimulationLoop(scheduler, () -> city, this);
  public final MicropolisDrawingArea map = new MicropolisDrawingArea(city);
  public final ZoomController zoom = new ZoomController(map, new JScrollPane(map), settings);
  public final RecentCities recent = new RecentCities(settings, () -> {});
  final List<Runnable> autosaveWrites = new ArrayList<>();
  public Path autosaveDirectory = Path.of("target", "no-autosaves");
  final Autosave autosave =
      new Autosave(
          () -> new AutosaveFolder(autosaveDirectory),
          clock,
          autosaveWrites::add,
          () -> city,
          () -> settings.options().autosave());
  public final CityFiles files =
      new CityFiles(
          this,
          prompts,
          simulation,
          changes,
          recent,
          autosave,
          () -> new Micropolis(new Random(2)));
  public final AutosaveRestore restore =
      new AutosaveRestore(
          files,
          autosave,
          new CityReader(() -> new Micropolis(new Random(3))),
          prompts,
          simulation,
          changes);
  public final GameActions actions =
      new GameActions(() -> city, changes, simulation, settings, messages::add, destruction);
  public final SettingsActions preferences =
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
