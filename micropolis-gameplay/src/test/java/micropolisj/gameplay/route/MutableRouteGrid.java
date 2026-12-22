package micropolisj.gameplay.route;

import java.util.Random;

/**
 * A random grid of costs and goals, some with a walk ahead, that can get dearer and lose goals, but
 * never cheaper.
 */
final class MutableRouteGrid implements RouteGrid {

  private static final int[] COSTS = {0, 10, 10, 10, 10, 20, 40};
  private static final int GOAL_ODDS = 25;
  private static final int CHANGE_ODDS = 6;
  private static final int LONGEST_WALK = 6;
  private static final int WALK_COST = 15;

  private final int width;
  private final int[] costs;
  private final boolean[] goals;
  private final int[] walks;

  MutableRouteGrid(int width, int height, Random random) {
    this.width = width;
    costs = new int[width * height];
    goals = new boolean[width * height];
    walks = new int[width * height];
    for (int cell = 0; cell < costs.length; cell++) {
      costs[cell] = COSTS[random.nextInt(COSTS.length)];
      goals[cell] = random.nextInt(GOAL_ODDS) == 0;
      walks[cell] = random.nextBoolean() ? 0 : random.nextInt(LONGEST_WALK) + 1;
    }
  }

  /** Jams some cells, closes some, lengthens some walks and fills some goals. */
  void worsen(Random random) {
    for (int cell = 0; cell < costs.length; cell++) {
      if (random.nextInt(CHANGE_ODDS) == 0 && costs[cell] > 0) {
        costs[cell] = random.nextBoolean() ? costs[cell] + 10 : 0;
      }
      goals[cell] &= random.nextInt(CHANGE_ODDS) != 0;
      walks[cell] = Math.min(walks[cell] + random.nextInt(2), LONGEST_WALK);
    }
  }

  @Override
  public int costOf(int x, int y) {
    return costs[y * width + x];
  }

  @Override
  public int goalWalkOf(int x, int y) {
    return walks[y * width + x];
  }

  @Override
  public int walkCostOf(int tiles) {
    return tiles * WALK_COST;
  }

  @Override
  public boolean isGoal(int x, int y) {
    return goals[y * width + x];
  }
}
