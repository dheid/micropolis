package micropolisj.gameplay.route;

import static com.google.common.base.Preconditions.checkArgument;

import java.util.Arrays;

/**
 * Builds distance fields: for every passable cell of a grid the cheapest cost from it to the
 * nearest goal, without the cost of the cell itself. It goes backwards from all goals at once with
 * a ring of buckets (Dial's algorithm), because the costs are small integers. The arrays of the
 * work are allocated once, so that building allocates nothing.
 */
final class DistanceFields {

  /**
   * The ring of buckets, more than the dearest cell and the dearest walk cost; a jammed road or
   * rail costs 40, the longest walk 90.
   */
  private static final int BUCKETS = 128;

  private static final int NEIGHBORS = 4;
  private static final int NONE = -1;

  private final int width;
  private final int height;

  /** The cost of entering each cell, read once from the grid. */
  private final int[] costs;

  private final int[] heads = new int[BUCKETS];
  private final int[] cells;
  private final int[] next;

  private int entries;
  private int pending;

  DistanceFields(int width, int height) {
    checkArgument(width > 0 && height > 0, "empty grid: %s x %s", width, height);
    this.width = width;
    this.height = height;
    int size = width * height;
    costs = new int[size];
    // every cell is a goal or is improved at most once by each of its neighbors
    cells = new int[(NEIGHBORS + 1) * size];
    next = new int[(NEIGHBORS + 1) * size];
  }

  /**
   * Writes the field of the grid, {@link RemainingCosts#UNREACHABLE} where no goal can be reached.
   */
  void fill(int[] field, RouteGrid grid) {
    checkArgument(field.length == costs.length, "a field of another size: %s", field.length);
    Arrays.fill(heads, NONE);
    entries = 0;
    pending = 0;
    readGrid(field, grid);
    for (int distance = 0; pending > 0; distance++) {
      settle(field, distance);
    }
  }

  private void readGrid(int[] field, RouteGrid grid) {
    for (int cell = 0; cell < costs.length; cell++) {
      // only the traffic of a damaged file makes a cell dearer than the ring holds; a lower cost
      // is still a consistent lower bound of the grid as read, so the guided search stays exact on
      // it
      int cost = Math.min(grid.leastCostOf(cell % width, cell / width), BUCKETS - 1);
      costs[cell] = cost;
      field[cell] = RemainingCosts.UNREACHABLE;
      if (cost > 0 && grid.isGoal(cell % width, cell / width)) {
        improve(field, cell, walkCost(grid, cell));
      }
    }
  }

  /** Capped as the cost of a cell, which keeps it a lower bound. */
  private int walkCost(RouteGrid grid, int cell) {
    int walk = grid.walkCostOf(grid.goalWalkOf(cell % width, cell / width));
    return Math.min(walk, BUCKETS - 1);
  }

  /** Spreads the distance from the cells of its bucket to their neighbors. */
  private void settle(int[] field, int distance) {
    int bucket = distance % BUCKETS;
    int entry = heads[bucket];
    // the neighbors are dearer than the distance by less than a ring, so go to other buckets
    heads[bucket] = NONE;
    while (entry != NONE) {
      int cell = cells[entry];
      entry = next[entry];
      pending--;
      // a cell that was improved later on has a second, outdated entry
      if (field[cell] == distance) {
        spread(field, cell, distance + costs[cell]);
      }
    }
  }

  private void spread(int[] field, int cell, int through) {
    int x = cell % width;
    int y = cell / width;
    if (y > 0) {
      improve(field, cell - width, through);
    }
    if (x < width - 1) {
      improve(field, cell + 1, through);
    }
    if (y < height - 1) {
      improve(field, cell + width, through);
    }
    if (x > 0) {
      improve(field, cell - 1, through);
    }
  }

  private void improve(int[] field, int cell, int distance) {
    if (costs[cell] > 0 && distance < field[cell]) {
      field[cell] = distance;
      int bucket = distance % BUCKETS;
      cells[entries] = cell;
      next[entries] = heads[bucket];
      heads[bucket] = entries;
      entries++;
      pending++;
    }
  }
}
