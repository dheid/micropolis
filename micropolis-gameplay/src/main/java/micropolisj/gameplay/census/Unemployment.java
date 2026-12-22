package micropolisj.gameplay.census;

import java.util.function.Predicate;
import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CensusView;
import micropolisj.gameplay.setting.CityRule;

/** Rates the unemployment of a city, for the survey of the citizens and the crime of the city. */
public final class Unemployment {

  /** The highest rating. */
  public static final int MAX_RATING = 255;

  // a commercial or industrial citizen stands for eight jobs in the original
  private static final int JOBS_PER_WORKER = 8;

  private Unemployment() {}

  /**
   * The unemployment of a city from 0 to 255: the residents divided by the jobs, minus 1, times
   * 255. It is below 0 when the jobs exceed the residents and 0 when there are no jobs.
   */
  public static int rating(int residents, int commerce, int industry) {
    int jobs = (commerce + industry) * JOBS_PER_WORKER;
    if (jobs == 0) {
      return 0;
    }
    double ratio = (double) residents / jobs;
    return Math.min(MAX_RATING, (int) Math.floor((ratio - 1.0) * MAX_RATING));
  }

  /** The unemployment of the city of a census. */
  public static int rating(CensusView census) {
    return rating(
        census.get(CensusCounter.RESIDENTIAL_POPULATION),
        census.get(CensusCounter.COMMERCIAL_POPULATION),
        census.get(CensusCounter.INDUSTRIAL_POPULATION));
  }

  /** The unemployment that raises the crime: that of the census with the rule on, else 0. */
  public static int crimeRating(CensusView census, Predicate<CityRule> rules) {
    return rules.test(CityRule.UNEMPLOYMENT_CRIME) ? rating(census) : 0;
  }
}
