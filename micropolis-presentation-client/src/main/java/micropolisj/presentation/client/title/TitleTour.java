package micropolisj.presentation.client.title;

import static com.google.common.base.Preconditions.checkArgument;

import java.util.List;

/**
 * The closed path of the view over the city behind the welcome dialog: a few corners, walked at
 * {@link #TILES_PER_SECOND}, so that the view drifts slowly and comes back to its start without a
 * jump. It knows nothing of a screen; the caller turns the position into a view of the map.
 */
public final class TitleTour {
  /** How far the view moves in one second; slow enough to read as a drift, not as a scroll. */
  public static final double TILES_PER_SECOND = 0.5;

  private static final double MILLIS_PER_SECOND = 1000.0;

  /** The share of the map where the corners of {@link #over} lie, so that the edges stay out. */
  private static final double NEAR = 0.4;

  private static final double FAR = 0.6;

  private final List<TourPoint> corners;
  private final double lengthInTiles;

  /** A tour along the corners in this order and back from the last to the first. */
  public TitleTour(List<TourPoint> corners) {
    checkArgument(corners.size() >= 2, "A tour needs two points, not %s", corners.size());
    this.corners = List.copyOf(corners);
    double length = 0;
    for (int i = 0; i < this.corners.size(); i++) {
      length += distance(this.corners.get(i), this.corners.get((i + 1) % this.corners.size()));
    }
    checkArgument(length > 0, "All points of the tour are the same");
    lengthInTiles = length;
  }

  /** A tour around the middle of a map of the given size in tiles. */
  public static TitleTour over(int columns, int rows) {
    double left = columns * NEAR;
    double right = columns * FAR;
    double top = rows * NEAR;
    double bottom = rows * FAR;
    return new TitleTour(
        List.of(
            new TourPoint(left, top),
            new TourPoint(right, top),
            new TourPoint(right, bottom),
            new TourPoint(left, bottom)));
  }

  /** How long one round takes. */
  public long roundMillis() {
    return Math.round(lengthInTiles / TILES_PER_SECOND * MILLIS_PER_SECOND);
  }

  /** The place of the view after the given time since the start; every round is the same. */
  public TourPoint positionAfter(long elapsedMillis) {
    double walked =
        Math.floorMod(elapsedMillis, roundMillis()) / MILLIS_PER_SECOND * TILES_PER_SECOND;
    for (int i = 0; i < corners.size(); i++) {
      TourPoint from = corners.get(i);
      TourPoint to = corners.get((i + 1) % corners.size());
      double side = distance(from, to);
      if (walked <= side) {
        double share = side == 0 ? 0 : walked / side;
        return new TourPoint(
            from.x() + (to.x() - from.x()) * share, from.y() + (to.y() - from.y()) * share);
      }
      walked -= side;
    }
    return corners.get(0);
  }

  private static double distance(TourPoint from, TourPoint to) {
    return Math.hypot(to.x() - from.x(), to.y() - from.y());
  }
}
