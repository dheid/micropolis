package micropolisj.presentation.client.maplook.effect;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.Test;

/** The widths of the outline, the hatching and the gaps of the glowing preview. */
class PreviewShapeTest {
  private static final float TOLERANCE = 0.001f;

  @Test
  void drawsTheOutlineAsWideAsItsSixteenthsOfATile() {
    assertThat(PreviewGlow.outlinePixels(32))
        .isCloseTo(32f * PreviewGlow.OUTLINE_SIXTEENTHS / 16, within(TOLERANCE));
  }

  @Test
  void keepsTheOutlineAtLeastOnePixelWide() {
    assertThat(PreviewGlow.outlinePixels(2)).isGreaterThanOrEqualTo(1f);
  }

  @Test
  void spacesTheHatchingBySixteenthsOfATile() {
    assertThat(PreviewGlow.hatchSpacingPixels(32))
        .isCloseTo(32f * PreviewGlow.HATCH_SPACING_SIXTEENTHS / 16, within(TOLERANCE));
  }

  @Test
  void letsTheGlowReachFurtherThanTheOutlineIsWide() {
    assertThat(PreviewGlow.glowPixels(16)).isGreaterThan(PreviewGlow.outlinePixels(16));
  }

  @Test
  void breaksTheOutlineOfABlockedSpotAtEveryGap() {
    assertThat(PreviewGlow.gapPixels(32))
        .isCloseTo(32f * PreviewGlow.GAP_SIXTEENTHS / 16, within(TOLERANCE));
  }

  @Test
  void leavesTheOutlineOfABlockedSpotLongerThanItsGaps() {
    assertThat(PreviewGlow.gapPeriodPixels(32)).isGreaterThan(PreviewGlow.gapPixels(32));
  }

  @Test
  void drawsEachStripeOfTheHatchingThinnerThanItsSpacing() {
    assertThat(PreviewGlow.hatchStripePixels(32))
        .isLessThan(PreviewGlow.hatchSpacingPixels(32) / 2);
  }

  @Test
  void showsACursorAsBlockedWhenEveryTileIsBlocked() {
    assertThat(PreviewGlow.isBlocked(9, 9)).isTrue();
  }

  @Test
  void showsACursorAsOpenWhenOnlySomeTilesAreBlocked() {
    assertThat(PreviewGlow.isBlocked(9, 4)).isFalse();
  }

  @Test
  void showsACursorAsOpenWhenNoTileIsBlocked() {
    assertThat(PreviewGlow.isBlocked(9, 0)).isFalse();
  }
}
