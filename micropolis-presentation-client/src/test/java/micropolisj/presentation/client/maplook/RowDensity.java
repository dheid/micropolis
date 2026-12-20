package micropolisj.presentation.client.maplook;

import micropolisj.foundation.view.OverlayView;

/** A traffic density that is the same along each row. */
final class RowDensity implements OverlayView {
  private final int[] rows = new int[RoadMap.SIZE];

  RowDensity row(int y, int density) {
    rows[y] = density;
    return this;
  }

  @Override
  public int getCellSize() {
    return 1;
  }

  @Override
  public int getColumns() {
    return RoadMap.SIZE;
  }

  @Override
  public int getRows() {
    return RoadMap.SIZE;
  }

  @Override
  public int cellAt(int column, int row) {
    return rows[row];
  }

  @Override
  public int valueAt(int xpos, int ypos) {
    return rows[ypos];
  }
}
