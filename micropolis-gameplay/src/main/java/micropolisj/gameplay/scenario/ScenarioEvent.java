package micropolisj.gameplay.scenario;

/**
 * The disaster that a {@link Scenario} brings upon its city, and when it strikes. The timing is
 * that of {@code ScenarioDisaster} in {@code s_disast.c} of the original game, which counts the
 * weeks down and compares the remainder.
 */
public enum ScenarioEvent {
  /** Nothing strikes; the city only has to solve the problem it starts with. */
  NONE,

  /** The earth shakes once, at the end of the countdown. */
  EARTHQUAKE,

  /** A monster rises once, at the end of the countdown. */
  MONSTER,

  /** A nuclear power plant melts down once, at the end of the countdown. */
  MELTDOWN,

  /** The water rises again and again while the countdown runs. */
  FLOODS;

  /** How many weeks lie between two floods. */
  private static final int FLOOD_INTERVAL_WEEKS = 24;

  /**
   * Whether the disaster strikes in the week in which this many weeks of the countdown are left.
   * Repeated floods come every {@value #FLOOD_INTERVAL_WEEKS} weeks, the single disasters in the
   * last week.
   */
  public boolean strikesWith(int weeksLeft) {
    return switch (this) {
      case NONE -> false;
      case FLOODS -> weeksLeft % FLOOD_INTERVAL_WEEKS == 0;
      case EARTHQUAKE, MONSTER, MELTDOWN -> weeksLeft == 1;
    };
  }
}
