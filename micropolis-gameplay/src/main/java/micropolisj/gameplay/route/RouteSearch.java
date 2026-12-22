package micropolisj.gameplay.route;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkElementIndex;

import lombok.AccessLevel;
import lombok.Getter;

/**
 * Finds the cheapest route from the {@link RouteStarts} to the nearest goal of a {@link RouteGrid}.
 * Any goal ends a route. Of goals at the same cost the one with the smaller {@code y}, then the
 * smaller {@code x}, is reached, and of the ways there of the same cost the one over the cell with
 * the smaller {@code y}, then {@code x}.
 *
 * <p>It is an A* search with {@link RemainingCosts} as the lower bound; with the bound {@link
 * RemainingCosts#NONE} a uniform-cost search. Both find the same route: the bound is consistent (at
 * most the cost of entering a neighbor plus its bound, and at a goal the cost of the walk from it),
 * so a cell is taken from the heap with its cheapest cost, and every cell that may precede it is
 * cheaper and so comes first. A distance field stays consistent while costs only rise and goals
 * only vanish, because no way gets cheaper than it assumed.
 *
 * <p>A route may begin with a walk to its start and end with one from its goal, which count for the
 * cost but not as steps. A route that ends with a walk has at least one step.
 *
 * <p>All arrays are allocated once, so that a search allocates nothing.
 */
public final class RouteSearch {

  private static final int NEIGHBORS = 4;

  private final int width;

  private final int height;

  /** The number of cells; a node from here on is the second way through a crossing. */
  private final int cells;

  /** The cheapest known cost of each node, valid where the stamp is that of this search. */
  private final int[] costs;

  private final int[] predecessors;

  /** The number of steps of the route to each cell that {@link #costs} is the cost of. */
  private final int[] steps;

  private final int[] stamps;

  private final int[] route;

  private final CostHeap open;

  private final BestGoal best;

  private int stamp;

  private int length;

  /**
   * The cells the last search took from the heap with their cheapest cost, a measure of its work.
   */
  @Getter(AccessLevel.PACKAGE)
  private int expandedCells;

  public RouteSearch(int width, int height) {
    checkArgument(width > 0 && height > 0, "empty grid: %s x %s", width, height);
    this.width = width;
    this.height = height;
    cells = width * height;
    int nodes = 2 * cells;
    costs = new int[nodes];
    predecessors = new int[nodes];
    steps = new int[nodes];
    stamps = new int[nodes];
    route = new int[nodes];
    // every node is expanded once and adds at most both nodes of its neighbors, and may be a start
    open = new CostHeap((2 * NEIGHBORS + 1) * nodes);
    best = new BestGoal(width);
  }

  /**
   * Searches the cheapest route from any of the starts to a goal. A start costs what entering it
   * costs, so that a jammed one is left for an empty one. A cell keeps only its cheapest way, so a
   * goal behind it that only a dearer, shorter way reaches within the steps is missed.
   *
   * @return the number of cells of the route, start and goal included, or 0 when none of at most
   *     {@code maxSteps} steps was found
   */
  public int search(RouteStarts starts, RouteGrid grid, int maxSteps) {
    return search(starts, grid, maxSteps, RemainingCosts.NONE);
  }

  /**
   * The same search, guided by a lower bound of the cost ahead; it finds the same route, given that
   * the starts are passable.
   */
  int search(RouteStarts starts, RouteGrid grid, int maxSteps, RemainingCosts remaining) {
    checkArgument(maxSteps >= 0, "negative maximum of steps: %s", maxSteps);
    stamp++;
    length = 0;
    expandedCells = 0;
    best.clear();
    open.clear();
    enterStarts(starts, grid, remaining);
    // a goal with a walk ahead may be dearer than one that is found later
    while (!open.isEmpty() && open.firstEstimate() <= best.getCost()) {
      int cost = open.firstCost();
      int cell = open.removeFirst();
      // a cell that was reached more cheaply later on has a second, outdated entry
      if (cost == costs[cell]) {
        expandedCells++;
        if (cell < cells
            && grid.isGoal(cell % width, cell / width)
            && best.offer(cell, cost, steps[cell], grid)) {
          break;
        }
        if (steps[cell] < maxSteps) {
          expand(cell, grid, remaining);
        }
      }
    }
    return best.isFound() ? trace(best.getCell()) : 0;
  }

  private void enterStarts(RouteStarts starts, RouteGrid grid, RemainingCosts remaining) {
    for (int start = 0; start < starts.getCount(); start++) {
      int x = checkElementIndex(starts.columnOf(start), width);
      int y = checkElementIndex(starts.rowOf(start), height);
      int cell = y * width + x;
      int bound = remaining.costFrom(cell);
      if (bound != RemainingCosts.UNREACHABLE) {
        reach(cell, grid.costOf(x, y) + grid.walkCostOf(starts.walkOf(start)), cell, bound);
      }
    }
  }

  /** The column of a cell of the last route; step 0 is the start. */
  public int routeX(int step) {
    return route[checkElementIndex(step, length)] % width;
  }

  /** The row of a cell of the last route; step 0 is the start. */
  public int routeY(int step) {
    return route[checkElementIndex(step, length)] % cells / width;
  }

  /** Visits the neighbors in the order north, east, south, west. */
  private void expand(int node, RouteGrid grid, RemainingCosts remaining) {
    int cell = node % cells;
    int x = cell % width;
    int y = cell / width;
    if (y > 0) {
      enter(node, cell - width, grid, remaining);
    }
    if (x < width - 1) {
      enter(node, cell + 1, grid, remaining);
    }
    if (y < height - 1) {
      enter(node, cell + width, grid, remaining);
    }
    if (x > 0) {
      enter(node, cell - 1, grid, remaining);
    }
  }

  private void enter(int from, int to, RouteGrid grid, RemainingCosts remaining) {
    int bound = remaining.costFrom(to);
    if (bound == RemainingCosts.UNREACHABLE) {
      return;
    }
    int x = to % width;
    int y = to / width;
    int step = grid.costOf(x, y);
    if (step == 0) {
      return;
    }
    if (grid.canStep(from, to)) {
      relax(from, to, costs[from] + step, bound);
    }
    if (grid.isCrossing(x, y) && grid.canStep(from, to + cells)) {
      relax(from, to + cells, costs[from] + grid.secondCostOf(x, y), bound);
    }
  }

  private void relax(int from, int to, int cost, int bound) {
    if (stamps[to] != stamp || cost < costs[to]) {
      reach(to, cost, from, bound);
    } else if (cost == costs[to] && predecessors[to] != to && from < predecessors[to]) {
      // a bound changes the order of equally cheap predecessors, the route must not depend on it
      predecessors[to] = from;
      steps[to] = steps[from] + 1;
    }
  }

  private void reach(int cell, int cost, int predecessor, int bound) {
    stamps[cell] = stamp;
    costs[cell] = cost;
    predecessors[cell] = predecessor;
    steps[cell] = cell == predecessor ? 0 : steps[predecessor] + 1;
    open.add(cost + bound, cost, cell);
  }

  private int trace(int goal) {
    length = 1;
    for (int cell = goal; cell != predecessors[cell]; cell = predecessors[cell]) {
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
