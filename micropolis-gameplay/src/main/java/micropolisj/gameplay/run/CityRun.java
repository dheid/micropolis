package micropolisj.gameplay.run;

import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.random.RandomGenerator;
import lombok.Getter;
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

  /**
   * Whether the run began with {@link #begin} in this city, so that everything that happened in it
   * is known to whoever watched from the start; a run that came with a city file was not.
   */
  @Getter private boolean foundedHere;

  /** Creates the run of a city that takes its chance from the given generator. */
  public CityRun(RandomGenerator random) {
    this.random = checkNotNull(random, "random");
  }

  /** The run as it stands, or nothing for a city without one. */
  public Optional<RunState> getState() {
    return Optional.ofNullable(state);
  }

  /**
   * The run of a loaded city file takes the place of the one before, {@code null} for a file that
   * keeps none.
   */
  public void setState(@Nullable RunState loaded) {
    state = loaded;
    foundedHere = false;
  }

  /** Lets the city play the given run from now on, instead of the one it may have had. */
  public void begin(RunState run) {
    state = checkNotNull(run, "run");
    foundedHere = true;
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
   * Notes that the city was brought back to another moment. The run of the moment describes the
   * restored city, so its start and years count; a moment without one, from an earlier game, leaves
   * the played run. Either way the run keeps the aids of the one played until then and holds no
   * year that had not been closed. A city that played without a run gets none, because nobody noted
   * the aids it used since it lost it.
   *
   * @param moment the run that the moment keeps, {@code null} if it keeps none
   * @param closedWeek the last week whose evaluation had happened at that moment
   */
  public void wentBack(@Nullable RunState moment, int closedWeek) {
    if (state != null) {
      RunState brought = moment == null ? state : moment.withAidsOf(state);
      state = brought.until(closedWeek).withAid(RunAid.WENT_BACK);
    }
  }

  /** Notes that the city was opened from a file that is older than what the run had reached. */
  public void openedOlderSave() {
    note(RunAid.WENT_BACK);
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
