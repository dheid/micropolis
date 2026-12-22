package micropolisj.gameplay.route;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * The cheapest goal a {@link RouteSearch} found so far, with the cost of the walk from it; of goals
 * of the same cost the one with the smaller index.
 */
@RequiredArgsConstructor
final class BestGoal {

  private static final int NONE = -1;

  private final int width;

  @Getter(AccessLevel.PACKAGE)
  private int cell = NONE;

  /** The cost of the route and the walk, more than any other while no goal is found. */
  @Getter(AccessLevel.PACKAGE)
  private int cost = Integer.MAX_VALUE;

  void clear() {
    cell = NONE;
    cost = Integer.MAX_VALUE;
  }

  boolean isFound() {
    return cell != NONE;
  }

  /**
   * Takes the goal if it is better than the one before. People do not walk to a station only to
   * walk on from there, so a route without a step does not end with a walk.
   *
   * @param routeCost the cost of the route to the goal
   * @param steps the steps of that route
   * @return whether the search is over: of the cells of the same estimate the goals without a walk
   *     come last, because they have the highest cost
   */
  boolean offer(int goal, int routeCost, int steps, RouteGrid grid) {
    int walk = grid.goalWalkOf(goal % width, goal / width);
    if (walk > 0 && steps == 0) {
      return false;
    }
    int total = routeCost + grid.walkCostOf(walk);
    if (total < cost || (total == cost && goal < cell)) {
      cell = goal;
      cost = total;
    }
    return walk == 0;
  }
}
