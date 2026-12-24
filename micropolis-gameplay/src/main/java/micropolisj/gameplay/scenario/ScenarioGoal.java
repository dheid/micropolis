package micropolisj.gameplay.scenario;

/**
 * What a city must have achieved when the deadline of its {@link Scenario} is reached. The
 * thresholds are those of {@code DoScenarioScore} in {@code s_msg.c} of the original game.
 */
public enum ScenarioGoal {
  /** The city has grown to a metropolis, which takes more than 100,000 inhabitants. */
  GROWN_TO_METROPOLIS,

  /** The traffic flows freely again. */
  TRAFFIC_UNDER_CONTROL,

  /** The crime rate has come down. */
  CRIME_UNDER_CONTROL,

  /** The citizens rate their city better than a newly founded one. */
  GOOD_CITY_RATING;

  /** The lowest city class that counts as a metropolis. */
  private static final int METROPOLIS = 4;

  /** The highest average traffic density that still counts as free-flowing. */
  private static final int CALM_TRAFFIC = 80;

  /** The highest average crime rate that still counts as under control. */
  private static final int LOW_CRIME = 60;

  /** The rating of a newly founded city, which a good one must beat. */
  private static final int NEUTRAL_RATING = 500;

  /** The number a standing is compared with: a city class, an average or a score. */
  public int threshold() {
    return switch (this) {
      case GROWN_TO_METROPOLIS -> METROPOLIS;
      case TRAFFIC_UNDER_CONTROL -> CALM_TRAFFIC;
      case CRIME_UNDER_CONTROL -> LOW_CRIME;
      case GOOD_CITY_RATING -> NEUTRAL_RATING;
    };
  }

  /** Whether a city in this standing has reached the goal. */
  public boolean isMetBy(CityStanding standing) {
    return switch (this) {
      case GROWN_TO_METROPOLIS -> standing.cityClass() >= METROPOLIS;
      case TRAFFIC_UNDER_CONTROL -> standing.trafficAverage() < CALM_TRAFFIC;
      case CRIME_UNDER_CONTROL -> standing.crimeAverage() < LOW_CRIME;
      case GOOD_CITY_RATING -> standing.cityScore() > NEUTRAL_RATING;
    };
  }
}
