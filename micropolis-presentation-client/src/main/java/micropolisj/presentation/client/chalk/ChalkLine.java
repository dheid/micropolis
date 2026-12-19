package micropolisj.presentation.client.chalk;

import com.google.common.collect.ImmutableList;
import java.util.List;

/**
 * One line of chalk, from the place it was put down to the place it was lifted; one place is a dot.
 */
public record ChalkLine(List<ChalkPoint> points) {

  public ChalkLine {
    points = ImmutableList.copyOf(points);
  }

  ChalkLine extendedBy(ChalkPoint point) {
    if (points.getLast().equals(point)) {
      return this;
    }
    return new ChalkLine(ImmutableList.<ChalkPoint>builder().addAll(points).add(point).build());
  }

  // the test of the original: the eraser takes a segment whose bounding box it covers
  boolean touches(ChalkPoint centre) {
    ChalkPoint from = points.getFirst();
    for (ChalkPoint to : points) {
      if (reaches(centre.x(), from.x(), to.x()) && reaches(centre.y(), from.y(), to.y())) {
        return true;
      }
      from = to;
    }
    return false;
  }

  // whether the eraser, a tile wide around its centre, overlaps that stretch of one axis
  private static boolean reaches(int centre, int from, int to) {
    int half = ChalkPoint.UNITS_PER_TILE / 2;
    return centre + half >= Math.min(from, to) && centre - half <= Math.max(from, to);
  }
}
