package micropolisj.gameplay.run;

import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.random.RandomGenerator;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.setting.Tuning;
import org.jspecify.annotations.Nullable;

/**
 * The run of a city, if it has one: sample cities, lessons and the files of earlier games have
 * none. It only remembers and never changes the result of the simulation.
 */
public final class CityRun implements AidWatch {

  private final RandomGenerator random;

  private @Nullable RunState state;

  /** Creates the run of a city that takes its chance from the given generator. */
  public CityRun(RandomGenerator random) {
    this.random = checkNotNull(random, "random");
  }

  /** The run as it stands, or nothing for a city without one. */
  public Optional<RunState> getState() {
    return Optional.ofNullable(state);
  }

  /** Lets the city play the given run from now on, instead of the one it may have had. */
  public void begin(RunState run) {
    state = checkNotNull(run, "run");
  }

  /**
   * Adds the numbers of the yearly evaluation to the run. A city without a run ignores them, and so
   * does a run in the week it started, because a new city is evaluated in its first week already.
   */
  public void yearClosed(int week, int population, int rating) {
    if (state != null && week > state.startWeek()) {
      state = state.afterYear(new RunYear(population, rating));
    }
  }

  @Override
  public void fundsKeywordUsed() {
    note(RunAid.FUNDS_KEYWORD);
  }

  @Override
  public void choicesChanged(int level, GameMode mode, Set<CityRule> rules, Tuning tuning) {
    if (state == null) {
      return;
    }
    if (level < state.level()) {
      note(RunAid.EASIER_LEVEL);
    }
    if (state.differsFrom(mode, rules) || !Tuning.DEFAULT.equals(tuning)) {
      note(RunAid.CHANGED_RULES);
    }
  }

  /**
   * Notes that the city was brought back to an earlier moment: the run keeps its aids and drops the
   * years that had not been closed by then.
   *
   * @param closedWeek the last week whose evaluation had happened at that moment
   */
  public void wentBack(int closedWeek) {
    if (state != null) {
      state = state.until(closedWeek);
      note(RunAid.WENT_BACK);
    }
  }

  /**
   * Sets the seed of the generator of the city, so that the seed alone gives everything that
   * follows. Only a {@link Random} takes a seed.
   */
  public void plant(long seed) {
    checkState(random instanceof Random, "only a java.util.Random takes a seed");
    ((Random) random).setSeed(seed);
  }

  private void note(RunAid aid) {
    if (state != null) {
      state = state.withAid(aid);
    }
  }
}
