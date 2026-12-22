package micropolisj.gameplay.census;

/** Judges whether a series of the history has risen clearly within a year. */
final class RisingTrend {

  /** The short-term history has one entry every four weeks, so twelve of them make a year. */
  private static final int ENTRIES_PER_YEAR = 12;

  /** The share of the hard limit from which a rise is worth a warning: half of it. */
  private static final int LIMIT_DIVISOR = 2;

  /** A clear rise is at least a quarter: five parts now for four parts a year ago. */
  private static final int PARTS_BEFORE = 4;

  private static final int PARTS_NOW = 5;

  private RisingTrend() {}

  static boolean isRising(int[] series, int hardLimit) {
    int now = series[0];
    int yearAgo = series[ENTRIES_PER_YEAR];
    // 0 stands for a year the city has not recorded yet
    return yearAgo != 0
        && now >= hardLimit / LIMIT_DIVISOR
        && now * PARTS_BEFORE >= yearAgo * PARTS_NOW;
  }
}
