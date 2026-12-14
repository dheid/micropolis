package micropolisj.playtest;

import java.io.IOException;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Random;
import java.util.Set;
import micropolisj.engine.CityStorage;
import micropolisj.engine.Micropolis;
import micropolisj.engine.generation.MapGenerator;
import micropolisj.engine.setting.GameLevel;
import micropolisj.playtest.answer.ActionOutcome;
import micropolisj.playtest.answer.Advance;
import micropolisj.playtest.answer.CityReport;
import micropolisj.playtest.answer.Difficulty;
import micropolisj.playtest.answer.DrainedEvents;
import micropolisj.playtest.answer.SaveOutcome;
import micropolisj.playtest.answer.StepOutcome;
import micropolisj.playtest.answer.StopReason;
import micropolisj.playtest.check.Inspector;
import micropolisj.playtest.command.SessionControl;
import micropolisj.playtest.protocol.CommandException;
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
    Micropolis founded = new Micropolis(new Random(seed));
    new MapGenerator(founded.getCityMap(), founded.getRandom(), founded.getMapEvents())
        .generateNewCity(seed);
    founded.getSettings().setGameLevel(difficulty);
    founded.getBudget().setTotalFunds(GameLevel.getStartingFunds(difficulty));
    return played.play(founded, seed);
  }

  @Override
  public ActionOutcome load(long seed, String file) throws CommandException {
    Micropolis loaded = new Micropolis(new Random(seed));
    try {
      CityStorage.open(files.toRead(file), loaded);
      files.loaded(file);
    } catch (IOException e) {
      throw new CommandException("cannot load " + file + ": " + e.getMessage(), e);
    }
    return played.play(loaded, seed);
  }

  @Override
  public SaveOutcome save(String file) throws CommandException {
    try {
      CityStorage.save(played.wholeCity(), files.toWrite(file));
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
