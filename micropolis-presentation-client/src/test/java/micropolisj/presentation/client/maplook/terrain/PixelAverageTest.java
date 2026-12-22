package micropolisj.presentation.client.maplook.terrain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PixelAverageTest {
  private static final int BLACK = 0xFF000000;
  private static final int WHITE = 0xFFFFFFFF;
  private static final int CLEAR = 0x00FFFFFF;
  private static final int RED = 0xFFFF0000;

  private static int single(int... pixels) {
    return PixelAverage.scaledDown(pixels, pixels.length, 1, 1, 1)[0];
  }

  @ParameterizedTest
  @ValueSource(ints = {0xFF010203, 0xFFC87828, WHITE, 0x80402010})
  void keepsTheColorOfAnEvenArea(int color) {
    assertThat(single(color, color)).isEqualTo(color);
  }

  // half the light of white is the byte 186, not 127, so that thin lines keep their brightness
  @Test
  void averagesTheLightAndNotTheBytes() {
    assertThat(single(BLACK, WHITE)).isEqualTo(0xFFBABABA);
  }

  @Test
  void averagesTheOpacity() {
    assertThat(single(RED, CLEAR) >>> 24).isEqualTo(128);
  }

  @Test
  void takesNoColorFromAClearPixel() {
    assertThat(single(RED, CLEAR) & CLEAR).isEqualTo(0xFF0000);
  }

  @Test
  void leavesAFullyClearAreaClear() {
    assertThat(single(CLEAR, CLEAR) >>> 24).isZero();
  }

  @Test
  void readsEachRowAndColumnOfItsOwn() {
    int[] quarters = {RED, RED, WHITE, WHITE, RED, RED, WHITE, WHITE, BLACK, BLACK, RED, RED};

    assertThat(PixelAverage.scaledDown(quarters, 4, 3, 2, 3))
        .containsExactly(RED, WHITE, RED, WHITE, BLACK, RED);
  }

  // three pixels become two, so each takes a whole one and half of the middle one
  @Test
  void sharesAPixelBetweenTheTwoItLiesIn() {
    int[] small = PixelAverage.scaledDown(new int[] {BLACK, WHITE, BLACK}, 3, 1, 2, 1);

    assertThat(small[0]).isEqualTo(small[1]).isNotEqualTo(BLACK);
  }

  @Test
  void refusesToEnlargeAPicture() {
    assertThatThrownBy(() -> PixelAverage.scaledDown(new int[] {BLACK}, 1, 1, 2, 1))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
