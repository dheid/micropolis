package micropolisj.presentation.client.district;

import java.util.function.IntBinaryOperator;
import micropolisj.foundation.view.OverlayView;

/** An overlay with one section for every tile, whose values a test gives as a function. */
public record FakeOverlay(IntBinaryOperator values) implements OverlayView {

  public static FakeOverlay constant(int value) {
    return new FakeOverlay((xpos, ypos) -> value);
  }

  @Override
  public int getCellSize() {
    return 1;
  }

  @Override
  public int getColumns() {
    return 20;
  }

  @Override
  public int getRows() {
    return 20;
  }

  @Override
  public int cellAt(int column, int row) {
    return values.applyAsInt(column, row);
  }

  @Override
  public int valueAt(int xpos, int ypos) {
    return values.applyAsInt(xpos, ypos);
  }
}
