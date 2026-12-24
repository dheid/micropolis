package micropolisj.gameplay.goal;

import java.util.Arrays;
import java.util.Optional;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * A goal that a player may choose for a city in free play. A goal has no deadline and no reward; it
 * is judged by the numbers of each yearly evaluation.
 */
@RequiredArgsConstructor
public enum CityGoal {

  /** Nearly all zones have power, year after year. */
  RELIABLE_POWER(1, 5),

  /** The city has grown big. */
  BIG_CITY(2, 1),

  /** The city spends no more than it earns, year after year. */
  BALANCED_BUDGET(3, 10),

  /** The city has saved up a lot of money and owes none. */
  FULL_TREASURY(4, 1),

  /** As many people live in the city again as before a slump. */
  RECOVERY(5, 1);

  /** The percentage of the zones that need power for {@link #RELIABLE_POWER}. */
  public static final int POWERED_PERCENT = 95;

  /** The fewest zones for {@link #RELIABLE_POWER}, so that a hamlet does not reach it. */
  public static final int MIN_ZONES = 30;

  /** The people {@link #BIG_CITY} takes, with whom the game calls a city a capital. */
  public static final int BIG_POPULATION = 50_000;

  /** The fewest people for {@link #BALANCED_BUDGET}, with whom the game calls a city a town. */
  public static final int TOWN_POPULATION = 2_000;

  /** The money {@link #FULL_TREASURY} takes. */
  public static final int FULL_FUNDS = 100_000;

  private static final long PERCENT = 100;

  /** The number that files keep; never renumber a goal or use the number of a removed one. */
  @Getter private final int number;

  /** How many years in a row the condition has to hold. */
  @Getter private final int years;

  /**
   * Whether the condition of this goal holds in the year, after the progress of the years before.
   */
  boolean isMetBy(CityYear year, GoalProgress before) {
    return switch (this) {
      case RELIABLE_POWER -> hasReliablePower(year);
      case BIG_CITY -> year.population() >= BIG_POPULATION;
      case BALANCED_BUDGET -> year.population() >= TOWN_POPULATION && year.cashFlow() >= 0;
      case FULL_TREASURY -> year.funds() >= FULL_FUNDS && year.debt() == 0;
      case RECOVERY -> before.fallen() && year.population() >= before.peakPopulation();
    };
  }

  /** The goal of this number, unless a newer game wrote it. */
  public static Optional<CityGoal> numbered(int number) {
    return Arrays.stream(values()).filter(goal -> goal.number == number).findFirst();
  }

  private static boolean hasReliablePower(CityYear year) {
    long zones = (long) year.poweredZones() + year.unpoweredZones();
    return zones >= MIN_ZONES && year.poweredZones() * PERCENT >= zones * POWERED_PERCENT;
  }
}
