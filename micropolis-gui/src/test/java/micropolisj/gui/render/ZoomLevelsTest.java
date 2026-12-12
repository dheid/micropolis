package micropolisj.gui.render;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ZoomLevelsTest {

  @Test
  void zoomInFromNativeSizeGoesToNonIntegerLevel() {
    assertThat(MicropolisDrawingArea.nextZoomSize(16, 1)).isEqualTo(24);
  }

  @Test
  void zoomInFromNonIntegerLevelGoesToMaximum() {
    assertThat(MicropolisDrawingArea.nextZoomSize(24, 1)).isEqualTo(32);
  }

  @Test
  void zoomInAtMaximumStaysAtMaximum() {
    assertThat(MicropolisDrawingArea.nextZoomSize(32, 1)).isEqualTo(32);
  }

  @Test
  void zoomOutFromNativeSizeGoesToNonIntegerLevel() {
    assertThat(MicropolisDrawingArea.nextZoomSize(16, -1)).isEqualTo(12);
  }

  @Test
  void zoomOutAtMinimumStaysAtMinimum() {
    assertThat(MicropolisDrawingArea.nextZoomSize(8, -1)).isEqualTo(8);
  }

  @Test
  void zoomInFromCustomSizeGoesToNextLevelAbove() {
    assertThat(MicropolisDrawingArea.nextZoomSize(20, 1)).isEqualTo(24);
  }

  @Test
  void zoomOutFromCustomSizeGoesToNextLevelBelow() {
    assertThat(MicropolisDrawingArea.nextZoomSize(20, -1)).isEqualTo(16);
  }

  @Test
  void snapsAnUnsupportedSizeToTheNearestLevel() {
    assertThat(ZoomLevels.nearest(23)).isEqualTo(24);
  }
}
