package micropolisj.gameplay.overlay;

import micropolisj.foundation.map.ZonePerimeter;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;

/**
 * The trips that arrived at each part of the city lately (0-255). Like the traffic it is no part of
 * the city file, because a few scans build it up again.
 */
public final class VisitMap implements Checkpointed {

  private static final int VISIT = 16;
  private static final int MOST = 255;

  private final int width;
  private final int height;
  private final OverlayGrid visits;

  VisitMap(int width, int height) {
    this.width = width;
    this.height = height;
    visits = new OverlayGrid(width, height, OverlayGrid.HALF);
  }

  /** Counts a trip that ends at this place. */
  public void addVisit(int x, int y) {
    visits.setValue(x, y, Math.min(visits.valueAt(x, y) + VISIT, MOST));
  }

  public int valueAt(int x, int y) {
    return visits.valueAt(x, y);
  }

  /**
   * The most visits of the places around the zone with this center, where the trips to it end.
   * Trips stop on the road beside their destination, never on the zone itself.
   */
  public int highestAround(int x, int y) {
    int highest = 0;
    for (int i = 0; i < ZonePerimeter.SIZE; i++) {
      int column = x + ZonePerimeter.columnOffset(i);
      int row = y + ZonePerimeter.rowOffset(i);
      if (column >= 0 && column < width && row >= 0 && row < height) {
        highest = Math.max(highest, visits.valueAt(column, row));
      }
    }
    return highest;
  }

  void clear() {
    visits.clear();
  }

  void decay() {
    for (int row = 0; row < visits.getRows(); row++) {
      for (int column = 0; column < visits.getColumns(); column++) {
        visits.setCell(column, row, visits.cellAt(column, row) / 2);
      }
    }
  }

  @Override
  public void sync(StateCursor state) {
    visits.sync(state);
  }
}
