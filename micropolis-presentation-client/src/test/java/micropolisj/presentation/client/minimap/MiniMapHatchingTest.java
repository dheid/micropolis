package micropolisj.presentation.client.minimap;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** The hatched levels of a legend are the worse half of its levels. */
class MiniMapHatchingTest {
  private static final int LEVELS = 4;

  @Test
  void firstHalfHatchesTheLowerLevels() {
    assertThat(MiniMapHatching.FIRST_HALF.covers(1, LEVELS)).isTrue();
  }

  @Test
  void firstHalfLeavesTheUpperLevels() {
    assertThat(MiniMapHatching.FIRST_HALF.covers(2, LEVELS)).isFalse();
  }

  @Test
  void secondHalfHatchesTheUpperLevels() {
    assertThat(MiniMapHatching.SECOND_HALF.covers(2, LEVELS)).isTrue();
  }

  @Test
  void secondHalfLeavesTheLowerLevels() {
    assertThat(MiniMapHatching.SECOND_HALF.covers(1, LEVELS)).isFalse();
  }

  @Test
  void noneHatchesNothing() {
    assertThat(MiniMapHatching.NONE.covers(3, LEVELS)).isFalse();
  }
}
