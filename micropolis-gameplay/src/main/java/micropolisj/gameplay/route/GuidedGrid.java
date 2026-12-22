package micropolisj.gameplay.route;

import java.util.function.LongSupplier;

/**
 * A grid of trips whose searches share a distance field once that pays: a field costs about as much
 * as expanding all cells of the map, so it is built only after the plain searches have expanded
 * more than an eighth of them since the last relief. Small cities never pay for one. A relief,
 * which could make a trip cheaper or add a goal, throws the field away.
 */
final class GuidedGrid implements TripRouter {

  /** The share of the cells of the map that plain searches expand before a field is built. */
  private static final int RENT_SHARE = 8;

  private final RouteGrid grid;
  private final DistanceFields builder;
  private final LongSupplier reliefs;
  private final int[] field;
  private final RemainingCosts ofField;

  /** The reliefs that the field and the expanded cells belong to. */
  private long seen = -1;

  private int expanded;
  private boolean built;

  /**
   * @param reliefs a count that changes with every relief and is never negative
   * @param size the number of cells of the grid
   */
  GuidedGrid(RouteGrid grid, DistanceFields builder, LongSupplier reliefs, int size) {
    this.grid = grid;
    this.builder = builder;
    this.reliefs = reliefs;
    int[] distances = new int[size];
    field = distances;
    ofField = cell -> distances[cell];
  }

  @Override
  public int search(RouteSearch routes, RouteStarts starts, int maxSteps) {
    forgetAfterRelief();
    if (!built && expanded > field.length / RENT_SHARE) {
      builder.fill(field, grid);
      built = true;
    }
    int length = routes.search(starts, grid, maxSteps, built ? ofField : RemainingCosts.NONE);
    if (!built) {
      expanded += routes.getExpandedCells();
    }
    return length;
  }

  private void forgetAfterRelief() {
    long now = reliefs.getAsLong();
    if (now != seen) {
      seen = now;
      expanded = 0;
      built = false;
    }
  }
}
