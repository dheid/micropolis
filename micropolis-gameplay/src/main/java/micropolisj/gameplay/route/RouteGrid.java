package micropolisj.gameplay.route;

/**
 * The cells a {@link RouteSearch} walks over. A node is a cell as {@code y * width + x}; a crossing
 * has a second node, the cell plus the number of cells, for the second way through it.
 */
public interface RouteGrid {

  /** The cost of entering the cell, or 0 when it is not passable. */
  int costOf(int x, int y);

  /** Whether a route may end in this cell, which it never does the second way of a crossing. */
  boolean isGoal(int x, int y);

  /** The tiles people walk from a goal to the destination; 0 where it lies beside the goal. */
  default int goalWalkOf(int x, int y) {
    return 0;
  }

  /** The cost of walking so many tiles to a start or from a goal. */
  default int walkCostOf(int tiles) {
    return 0;
  }

  /** Whether a route may step from one node to a neighbor node. */
  default boolean canStep(int from, int to) {
    return true;
  }

  /** Whether a cell is passed in two ways that a route cannot change between. */
  default boolean isCrossing(int x, int y) {
    return false;
  }

  /** The cost of entering a crossing the second way. */
  default int secondCostOf(int x, int y) {
    return costOf(x, y);
  }

  /** The least cost of entering the cell, for a lower bound of the cost of a route. */
  default int leastCostOf(int x, int y) {
    return isCrossing(x, y) ? Math.min(costOf(x, y), secondCostOf(x, y)) : costOf(x, y);
  }
}
