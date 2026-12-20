package micropolisj.presentation.playtest;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Random;
import java.util.Set;
import micropolisj.gameplay.City;
import micropolisj.gameplay.generation.InvalidTerrainSketchException;
import micropolisj.gameplay.generation.MapGenerator;
import micropolisj.gameplay.generation.TerrainSketch;
import micropolisj.gameplay.persistence.AtomicFile;
import micropolisj.gameplay.setting.GameLevel;
import micropolisj.presentation.playtest.answer.ActionOutcome;
import micropolisj.presentation.playtest.answer.Advance;
import micropolisj.presentation.playtest.answer.CityReport;
import micropolisj.presentation.playtest.answer.Difficulty;
import micropolisj.presentation.playtest.answer.DrainedEvents;
import micropolisj.presentation.playtest.answer.SaveOutcome;
import micropolisj.presentation.playtest.answer.StepOutcome;
import micropolisj.presentation.playtest.answer.StopReason;
import micropolisj.presentation.playtest.check.Inspector;
import micropolisj.presentation.playtest.command.SessionControl;
import micropolisj.presentation.playtest.protocol.CommandException;
import org.jspecify.annotations.Nullable;

/** The commands that start, keep and advance a city. */
final class SessionCommands implements SessionControl {

  private static final Set<StopReason> DEFAULT_STOPS =
      Collections.unmodifiableSet(EnumSet.complementOf(EnumSet.of(StopReason.MILESTONE)));

  private final PlayedCity played;
  private final int maxSteps;
  private final Inspector inspector;
  private final CityFiles files;
  private int remainingSteps;

  SessionCommands(PlayedCity played, int maxSteps, Inspector inspector, CityFiles files) {
    this.files = files;
    this.inspector = inspector;
    this.played = played;
    this.maxSteps = maxSteps;
    this.remainingSteps = maxSteps;
  }

  boolean isStepLimitReached() {
    return remainingSteps == 0;
  }

  int stepsTaken() {
    return maxSteps - remainingSteps;
  }

  @Override
  public ActionOutcome found(long seed, @Nullable Difficulty chosen) {
    int difficulty = chosen == null ? GameLevel.MIN_LEVEL : chosen.getLevel();
    City founded = new City(new Random(seed));
    new MapGenerator(founded.getCityMap(), founded.getRandom(), founded.getMapEvents())
        .generateNewCity(seed);
    setUp(founded, difficulty);
    return played.play(founded, seed);
  }

  @Override
  public ActionOutcome foundOnTerrain(long seed, String file) throws CommandException {
    City founded = new City(new Random(seed));
    try {
      try (BufferedReader in = new BufferedReader(new InputStreamReader(files.read(file), UTF_8))) {
        TerrainSketch sketch = TerrainSketch.parse(in.lines().toList());
        new MapGenerator(founded.getCityMap(), founded.getRandom(), founded.getMapEvents())
            .drawSketch(sketch);
      }
      files.loaded(file);
    } catch (IOException | UncheckedIOException | InvalidTerrainSketchException e) {
      throw new CommandException("cannot read terrain " + file + ": " + e.getMessage(), e);
    }
    setUp(founded, GameLevel.MIN_LEVEL);
    return played.playDrawing(founded, seed);
  }

  @Override
  public ActionOutcome grantFunds(int amount) throws CommandException {
    if (!played.isDrawing()) {
      throw new CommandException("funds can be set only in a city founded by terrain");
    }
    Range.require(amount, 0, Integer.MAX_VALUE);
    PlayedParts drawn = played.current();
    drawn.budget().setTotalFunds(amount);
    return played.outcome(null, drawn);
  }

  private static void setUp(City founded, int difficulty) {
    founded.getSettings().setGameLevel(difficulty);
    founded.getBudget().setTotalFunds(GameLevel.getStartingFunds(difficulty));
  }

  @Override
  public ActionOutcome load(long seed, String file) throws CommandException {
    City loaded = new City(new Random(seed));
    try {
      try (InputStream in = files.read(file)) {
        loaded.getStorage().open(in);
      }
      files.loaded(file);
    } catch (IOException e) {
      throw new CommandException("cannot load " + file + ": " + e.getMessage(), e);
    }
    return played.play(loaded, seed);
  }

  @Override
  public SaveOutcome save(String file) throws CommandException {
    try {
      AtomicFile.write(files.toWrite(file), played.current().storage()::save);
    } catch (IOException e) {
      throw new CommandException("cannot save " + file + ": " + e.getMessage(), e);
    }
    return new SaveOutcome(file);
  }

  @Override
  public StepOutcome step(int wanted, @Nullable Set<StopReason> stops) throws CommandException {
    PlayedParts running = played.current();
    Range.require(wanted, 1, Integer.MAX_VALUE);
    played.getEvents().drain();
    Advance advance =
        new CityClock(
                running.simulation(),
                running.budget(),
                running.settings(),
                running.inspected(),
                played.getEvents(),
                inspector)
            .advance(Math.min(wanted, remainingSteps), stops == null ? DEFAULT_STOPS : stops);
    remainingSteps -= advance.steps();
    inspector.inspectSaveAndLoad(running.inspected());
    String stop =
        CityClock.DONE.equals(advance.stop()) && advance.steps() < wanted
            ? "STEP_LIMIT"
            : advance.stop();
    DrainedEvents drained = played.getEvents().drain();
    return new StepOutcome(
        advance.steps(),
        stop,
        played.getShortStatus().changes(running.reported()),
        drained.events(),
        drained.moreEvents(),
        StopReason.BUDGET.name().equals(stop) ? CityReport.budget(running.reported()) : null);
  }
}
