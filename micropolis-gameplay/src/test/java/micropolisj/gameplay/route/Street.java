package micropolisj.gameplay.route;

import lombok.RequiredArgsConstructor;

/** A row of 9 cells of cost 10 with a goal at each end, from which people walk on. */
@RequiredArgsConstructor
final class Street implements RouteGrid {

  private static final int LAST = 8;
  private static final int COST = 10;

  private final int walkInTheWest;
  private final int walkInTheEast;

  @Override
  public int costOf(int x, int y) {
    return COST;
  }

  @Override
  public boolean isGoal(int x, int y) {
    return x == 0 || x == LAST;
  }

  @Override
  public int goalWalkOf(int x, int y) {
    return x == 0 ? walkInTheWest : walkInTheEast;
  }

  @Override
  public int walkCostOf(int tiles) {
    return tiles * COST;
  }
}
