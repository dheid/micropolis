package micropolisj.gui;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import micropolisj.engine.Micropolis;
import org.junit.jupiter.api.Test;

class MicropolisDrawingAreaTest {

  @Test
  void defaultsToBilinearInterpolation() {
    MicropolisDrawingArea drawingArea = new MicropolisDrawingArea(new Micropolis());

    assertThat(drawingArea.getInterpolationMode()).isEqualTo(InterpolationMode.BILINEAR);
  }

  @Test
  void switchingToNearestNeighbourUpdatesMode() {
    MicropolisDrawingArea drawingArea = new MicropolisDrawingArea(new Micropolis());
    drawingArea.setInterpolationMode(InterpolationMode.NEAREST_NEIGHBOR);

    assertThat(drawingArea.getInterpolationMode()).isEqualTo(InterpolationMode.NEAREST_NEIGHBOR);
  }

  @Test
  void rejectsNullInterpolationMode() {
    MicropolisDrawingArea drawingArea = new MicropolisDrawingArea(new Micropolis());

    assertThatThrownBy(() -> drawingArea.setInterpolationMode(null))
        .isInstanceOf(NullPointerException.class);
  }
}
