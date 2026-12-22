package micropolisj.gameplay.route;

import java.util.Random;

/** A random grid of costs and goals that can get dearer and lose goals, but never cheaper. */
final class MutableRouteGrid implements RouteGrid {

  private static final int[] COSTS = {0, 10, 10, 10, 10, 20, 40};
  private static final int GOAL_ODDS = 25;
  private static final int CHANGE_ODDS = 6;

  private final int width;
  private final int[] costs;
  private final boolean[] goals;

  MutableRouteGrid(int width, int height, Random random) {
    this.width = width;
    costs = new int[width * height];
    goals = new boolean[width * height];
    for (int cell = 0; cell < costs.length; cell++) {
      costs[cell] = COSTS[random.nextInt(COSTS.length)];
      goals[cell] = random.nextInt(GOAL_ODDS) == 0;
    }
  }

  /** Jams some cells, closes some and fills some goals. */
  void worsen(Random random) {
    for (int cell = 0; cell < costs.length; cell++) {
      if (random.nextInt(CHANGE_ODDS) == 0 && costs[cell] > 0) {
        costs[cell] = random.nextBoolean() ? costs[cell] + 10 : 0;
      }
      goals[cell] &= random.nextInt(CHANGE_ODDS) != 0;
    }
  }

  @Override
  public int costOf(int x, int y) {
    return costs[y * width + x];
  }

  @Override
  public boolean isGoal(int x, int y) {
    return goals[y * width + x];
  }
}
