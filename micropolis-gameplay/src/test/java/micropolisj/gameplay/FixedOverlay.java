package micropolisj.gameplay;

import lombok.RequiredArgsConstructor;
import micropolisj.foundation.view.OverlayView;

/** An overlay with the same value everywhere, to set one reading of a place for a test. */
@RequiredArgsConstructor
final class FixedOverlay implements OverlayView {
  private final int value;

  @Override
  public int getCellSize() {
    return 1;
  }

  @Override
  public int getColumns() {
    return 1;
  }

  @Override
  public int getRows() {
    return 1;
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
