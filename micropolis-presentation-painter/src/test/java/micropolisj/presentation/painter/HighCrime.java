package micropolisj.presentation.painter;

import micropolisj.foundation.view.OverlayView;

/** A crime overlay of 2 by 2 tiles per cell that is high everywhere. */
final class HighCrime implements OverlayView {
  private static final int HIGH = 200;

  @Override
  public int getCellSize() {
    return 2;
  }

  @Override
  public int getColumns() {
    return 60;
  }

  @Override
  public int getRows() {
    return 50;
  }

  @Override
  public int cellAt(int column, int row) {
    return HIGH;
  }

  @Override
  public int valueAt(int xpos, int ypos) {
    return HIGH;
  }
}
