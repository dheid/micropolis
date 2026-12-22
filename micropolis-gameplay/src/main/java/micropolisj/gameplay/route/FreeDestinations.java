package micropolisj.gameplay.route;

import java.util.function.IntBinaryOperator;
import lombok.RequiredArgsConstructor;

/**
 * The cells of another grid, but a goal only while it is not full: the visits at it are below
 * {@link #FULL_VISITS}. Trips search it first, so that they go on to the next destination.
 */
@RequiredArgsConstructor
public final class FreeDestinations implements RouteGrid {

  /**
   * The visits at which a goal is full: three quarters of the range of 0 to 255, about 12 arrivals
   * of 16 without a decay in between.
   */
  public static final int FULL_VISITS = 192;

  private final RouteGrid grid;

  /** The visits at a cell, given its column and row. */
  private final IntBinaryOperator visits;

  @Override
  public int costOf(int x, int y) {
    return grid.costOf(x, y);
  }

  @Override
  public boolean isGoal(int x, int y) {
    return grid.isGoal(x, y) && visits.applyAsInt(x, y) < FULL_VISITS;
  }

  @Override
  public int goalWalkOf(int x, int y) {
    return grid.goalWalkOf(x, y);
  }

  @Override
  public int walkCostOf(int tiles) {
    return grid.walkCostOf(tiles);
  }

  @Override
  public boolean canStep(int from, int to) {
    return grid.canStep(from, to);
  }

  @Override
  public boolean isCrossing(int x, int y) {
    return grid.isCrossing(x, y);
  }

  @Override
  public int secondCostOf(int x, int y) {
    return grid.secondCostOf(x, y);
  }
}
