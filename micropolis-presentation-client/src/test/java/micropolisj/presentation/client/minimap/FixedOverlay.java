package micropolisj.presentation.client.minimap;

import micropolisj.foundation.view.OverlayView;

/** An overlay of 3 by 2 cells with one value everywhere. */
record FixedOverlay(int value) implements OverlayView {
  @Override
  public int getCellSize() {
    return 2;
  }

  @Override
  public int getColumns() {
    return 3;
  }

  @Override
  public int getRows() {
    return 2;
  }

  @Override
  public int cellAt(int column, int row) {
    return value;
  }

  @Override
  public int valueAt(int xpos, int ypos) {
    return value;
  }
}
