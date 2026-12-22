package micropolisj.gameplay.route;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkElementIndex;

/**
 * Finds the cheapest route from a cell to the nearest goal of a {@link RouteGrid}. Any goal ends a
 * route, so there is no distance to estimate: it is a uniform-cost search. Of goals at the same
 * cost the one with the smaller {@code y}, then the smaller {@code x}, is reached.
 *
 * <p>All arrays are allocated once, so that a search allocates nothing.
 */
public final class RouteSearch {

  private static final int NEIGHBORS = 4;

  private final int width;

  private final int height;

  /** The cheapest known cost of each cell, valid where the stamp is that of this search. */
  private final int[] costs;

  private final int[] predecessors;

  /** The number of steps of the route to each cell that {@link #costs} is the cost of. */
  private final int[] steps;

  private final int[] stamps;

  private final int[] route;

  private final CostHeap open;

  private int stamp;

  private int length;

  public RouteSearch(int width, int height) {
    checkArgument(width > 0 && height > 0, "empty grid: %s x %s", width, height);
    this.width = width;
    this.height = height;
    int size = width * height;
    costs = new int[size];
    predecessors = new int[size];
    steps = new int[size];
    stamps = new int[size];
    route = new int[size];
    // every cell is expanded once and adds at most its neighbors, plus the start
    open = new CostHeap(NEIGHBORS * size + 1);
  }

  /**
   * Searches the cheapest route from the start to a goal.
   *
   * @return the number of cells of the route, start and goal included, or 0 when no goal is
   *     reachable with a total cost of at most {@code maxCost}
   */
  public int search(int startX, int startY, RouteGrid grid, int maxCost) {
    checkArgument(maxCost >= 0, "negative maximum cost: %s", maxCost);
    return searchLimited(startX, startY, grid, maxCost, width * height);
  }

  /**
   * Searches a cheap route of at most {@code maxSteps} steps, whatever it costs. A cell keeps only
   * its cheapest way, so a goal behind it that only a dearer, shorter way reaches is missed.
   *
   * @return the number of cells of the route, start and goal included, or 0 when none was found
   */
  public int searchWithinSteps(int startX, int startY, RouteGrid grid, int maxSteps) {
    checkArgument(maxSteps >= 0, "negative maximum of steps: %s", maxSteps);
    return searchLimited(startX, startY, grid, Integer.MAX_VALUE, maxSteps);
  }

  private int searchLimited(int startX, int startY, RouteGrid grid, int maxCost, int maxSteps) {
    checkElementIndex(startX, width);
    checkElementIndex(startY, height);
    stamp++;
    length = 0;
    open.clear();
    int start = startY * width + startX;
    reach(start, 0, start);
    while (!open.isEmpty()) {
      int cost = open.firstCost();
      int cell = open.removeFirst();
      // a cell that was reached more cheaply later on has a second, outdated entry
      if (cost == costs[cell]) {
        if (grid.isGoal(cell % width, cell / width)) {
          return trace(start, cell);
        }
        if (steps[cell] < maxSteps) {
          expand(cell, grid, maxCost);
        }
      }
    }
    return 0;
  }

  /** Whether the last search reached the cell. */
  public boolean hasReached(int x, int y) {
    // before the first search every stamp is 0, as is the number of the search
    return stamp > 0 && stamps[y * width + x] == stamp;
  }

  /** The column of a cell of the last route; step 0 is the start. */
  public int routeX(int step) {
    return route[checkElementIndex(step, length)] % width;
  }

  /** The row of a cell of the last route; step 0 is the start. */
  public int routeY(int step) {
    return route[checkElementIndex(step, length)] / width;
  }

  /** Visits the neighbors in the order north, east, south, west. */
  private void expand(int cell, RouteGrid grid, int maxCost) {
    int x = cell % width;
    int y = cell / width;
    if (y > 0) {
      enter(cell, cell - width, grid, maxCost);
    }
    if (x < width - 1) {
      enter(cell, cell + 1, grid, maxCost);
    }
    if (y < height - 1) {
      enter(cell, cell + width, grid, maxCost);
    }
    if (x > 0) {
      enter(cell, cell - 1, grid, maxCost);
    }
  }

  private void enter(int from, int to, RouteGrid grid, int maxCost) {
    int step = grid.costOf(to % width, to / width);
    // compared by subtraction, so that the sum cannot overflow
    if (step > 0 && step <= maxCost - costs[from]) {
      int cost = costs[from] + step;
      if (stamps[to] != stamp || cost < costs[to]) {
        reach(to, cost, from);
      }
    }
  }

  private void reach(int cell, int cost, int predecessor) {
    stamps[cell] = stamp;
    costs[cell] = cost;
    predecessors[cell] = predecessor;
    steps[cell] = cell == predecessor ? 0 : steps[predecessor] + 1;
    open.add(cost, cell);
  }

  private int trace(int start, int goal) {
    length = 1;
    for (int cell = goal; cell != start; cell = predecessors[cell]) {
      length++;
    }
    int cell = goal;
    for (int step = length - 1; step >= 0; step--) {
      route[step] = cell;
      cell = predecessors[cell];
    }
    return length;
  }
}
