package micropolisj.presentation.client.maplook.effect;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.Test;

/** The outline of the glowing preview stands out on light and dark ground. */
class PreviewContrastTest {
  private static final int LIGHT_TILE = 0xF0F0F0;
  private static final int DARK_TILE = 0x101010;
  private static final int MIDDLE_TILE = 0x777777;
  private static final float WCAG_LARGE_CONTRAST = 3f;

  @Test
  void keepsTheOutlineReadableOnALightTile() {
    assertThat(PreviewContrast.ofOutlineOn(LIGHT_TILE)).isGreaterThanOrEqualTo(WCAG_LARGE_CONTRAST);
  }

  @Test
  void keepsTheOutlineReadableOnADarkTile() {
    assertThat(PreviewContrast.ofOutlineOn(DARK_TILE)).isGreaterThanOrEqualTo(WCAG_LARGE_CONTRAST);
  }

  @Test
  void keepsTheOutlineReadableOnAMiddleTile() {
    assertThat(PreviewContrast.ofOutlineOn(MIDDLE_TILE))
        .isGreaterThanOrEqualTo(WCAG_LARGE_CONTRAST);
  }

  @Test
  void measuresTheContrastOfBlackAndWhiteAsTwentyOneToOne() {
    assertThat(PreviewContrast.ratio(0xFFFFFF, 0x000000)).isCloseTo(21f, within(0.01f));
  }
}
