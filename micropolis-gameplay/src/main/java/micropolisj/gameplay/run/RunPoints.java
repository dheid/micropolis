package micropolisj.gameplay.run;

/**
 * The points of a year. One formula serves all boards: a big city nobody likes and a perfect
 * village both stay behind a big city people like, and a player can recompute it.
 */
final class RunPoints {

  /** The best rating of the yearly evaluation, with which every inhabitant counts one point. */
  static final int MAX_RATING = 1000;

  private RunPoints() {}

  /** The population times the share of the best rating, rounded down. */
  static long ofYear(int population, int rating) {
    return (long) population * rating / MAX_RATING;
  }
}
