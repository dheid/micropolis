package micropolisj.foundation.setting;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ZoomLevelsTest {

  @Test
  void zoomInFromNativeSizeGoesToNonIntegerLevel() {
    assertThat(ZoomLevels.next(16, 1)).isEqualTo(24);
  }

  @Test
  void zoomInFromNonIntegerLevelGoesToWholeLevel() {
    assertThat(ZoomLevels.next(24, 1)).isEqualTo(32);
  }

  @Test
  void zoomInGoesBeyondThePixelsOfThePictures() {
    assertThat(ZoomLevels.next(32, 1)).isEqualTo(48);
  }

  @Test
  void zoomInAtMaximumStaysAtMaximum() {
    assertThat(ZoomLevels.next(96, 1)).isEqualTo(96);
  }

  @Test
  void zoomOutFromNativeSizeGoesToNonIntegerLevel() {
    assertThat(ZoomLevels.next(16, -1)).isEqualTo(12);
  }

  @Test
  void zoomOutAtMinimumStaysAtMinimum() {
    assertThat(ZoomLevels.next(8, -1)).isEqualTo(8);
  }

  @Test
  void zoomInFromCustomSizeGoesToNextLevelAbove() {
    assertThat(ZoomLevels.next(20, 1)).isEqualTo(24);
  }

  @Test
  void zoomOutFromCustomSizeGoesToNextLevelBelow() {
    assertThat(ZoomLevels.next(20, -1)).isEqualTo(16);
  }

  @Test
  void snapsAnUnsupportedSizeToTheNearestLevel() {
    assertThat(ZoomLevels.nearest(23)).isEqualTo(24);
  }

  @Test
  void offersTheTileSizesInOrder() {
    assertThat(ZoomLevels.all()).containsExactly(8, 12, 16, 24, 32, 48, 64, 96);
  }
}
