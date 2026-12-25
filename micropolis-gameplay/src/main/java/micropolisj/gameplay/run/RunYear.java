package micropolisj.gameplay.run;

import static com.google.common.base.Preconditions.checkArgument;

/**
 * What a run had reached at the end of a year.
 *
 * @param population the people who lived in the city
 * @param rating the score of the yearly evaluation, from 0 to 1000; called rating to tell it from
 *     the points
 */
public record RunYear(int population, int rating) {

  /** The best rating of the yearly evaluation. */
  public static final int MAX_RATING = RunPoints.MAX_RATING;

  /** Refuses numbers that no evaluation gives. */
  public RunYear {
    checkArgument(population >= 0, "negative population: %s", population);
    checkArgument(rating >= 0 && rating <= RunPoints.MAX_RATING, "rating out of range: %s", rating);
  }

  /** The points of the year. */
  public long points() {
    return RunPoints.ofYear(population, rating);
  }
}
