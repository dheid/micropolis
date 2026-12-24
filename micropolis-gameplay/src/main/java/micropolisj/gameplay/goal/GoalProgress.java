package micropolisj.gameplay.goal;

import java.util.Optional;
import micropolisj.gameplay.state.StateCursor;

/**
 * How far a city is from a goal. The numbers are kept within what the simulation can produce,
 * because a city file is untrusted.
 *
 * @param goal the goal
 * @param yearsMet the years in a row in which its condition held, up to now
 * @param reached whether the city has reached the goal, which it never loses again
 * @param peakPopulation the most people who ever lived in the city, before it fell
 * @param fallen whether the population has fallen clearly below that peak
 */
public record GoalProgress(
    CityGoal goal, int yearsMet, boolean reached, int peakPopulation, boolean fallen) {

  /** More people than the map has room for, so that a file cannot claim a peak out of reach. */
  static final int MAX_PEAK = 2_000_000;

  /** What the population falls to at most, in percent of its peak, before the city has fallen. */
  public static final int FALLEN_PERCENT = 80;

  private static final long PERCENT = 100;

  /** Limits the numbers; only a goal that is reached has all its years. */
  public GoalProgress {
    yearsMet = reached ? goal.getYears() : Math.clamp(yearsMet, 0, goal.getYears() - 1);
    peakPopulation = Math.clamp(peakPopulation, 0, MAX_PEAK);
  }

  /** The progress of a goal that the player just chose. */
  public static GoalProgress begin(CityGoal goal) {
    return new GoalProgress(goal, 0, /* reached= */ false, 0, /* fallen= */ false);
  }

  /**
   * Syncs the progress of a goal with a checkpoint: a writing cursor takes the given one, a reading
   * cursor gives the one it holds, or none if this game does not know the goal.
   */
  static Optional<GoalProgress> sync(StateCursor state, GoalProgress written) {
    int number = state.sync(written.goal.getNumber());
    int yearsMet = state.sync(written.yearsMet);
    boolean reached = state.sync(written.reached);
    int peakPopulation = state.sync(written.peakPopulation);
    boolean fallen = state.sync(written.fallen);
    return CityGoal.numbered(number)
        .map(goal -> new GoalProgress(goal, yearsMet, reached, peakPopulation, fallen));
  }

  /** The progress after one more year. */
  public GoalProgress after(CityYear year) {
    if (reached) {
      return this;
    }
    int inARow = goal.isMetBy(year, this) ? yearsMet + 1 : 0;
    return new GoalProgress(
        goal,
        inARow,
        inARow >= goal.getYears(),
        peakAfter(year.population()),
        fallen || isFallTo(year.population()));
  }

  /** The peak rises only while the city has not fallen, and it counts from a town on. */
  private int peakAfter(int population) {
    return fallen || population < CityGoal.TOWN_POPULATION
        ? peakPopulation
        : Math.max(peakPopulation, population);
  }

  private boolean isFallTo(int population) {
    return peakPopulation > 0 && population * PERCENT <= (long) peakPopulation * FALLEN_PERCENT;
  }
}
