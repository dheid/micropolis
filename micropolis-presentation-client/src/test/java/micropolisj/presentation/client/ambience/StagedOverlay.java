package micropolisj.presentation.client.ambience;

import java.util.function.IntSupplier;
import micropolisj.foundation.view.OverlayView;

/** An overlay of the {@link StagedCity} with one value everywhere. */
record StagedOverlay(IntSupplier value) implements OverlayView {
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
    return value.getAsInt();
  }

  @Override
  public int valueAt(int xpos, int ypos) {
    return value.getAsInt();
  }
}
