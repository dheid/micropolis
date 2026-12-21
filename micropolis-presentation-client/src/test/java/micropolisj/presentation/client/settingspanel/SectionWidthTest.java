package micropolisj.presentation.client.settingspanel;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SectionWidthTest {
  private static final int WIDE_SCREEN = 1920;
  private static final int NARROW_SCREEN = 640;

  @Test
  @DisplayName("a wide screen gives the rows the preferred width")
  void wideScreenGivesPreferredWidth() {
    assertThat(SectionWidth.forAvailableWidth(WIDE_SCREEN)).isEqualTo(SectionWidth.PREFERRED);
  }

  @Test
  @DisplayName("a narrow screen keeps the least width")
  void narrowScreenKeepsMinimum() {
    assertThat(SectionWidth.forAvailableWidth(NARROW_SCREEN)).isEqualTo(SectionWidth.MINIMUM);
  }

  @Test
  @DisplayName("the whole dialog fits the screen where the least width does")
  void dialogFitsWhereTheMinimumFits() {
    int available = SectionWidth.MINIMUM + SectionWidth.REST_OF_DIALOG + 100;
    assertThat(SectionWidth.forAvailableWidth(available) + SectionWidth.REST_OF_DIALOG)
        .isLessThanOrEqualTo(available);
  }

  @Test
  @DisplayName("a wider screen never gives narrower rows")
  void growsWithTheScreen() {
    assertThat(SectionWidth.forAvailableWidth(NARROW_SCREEN + 100))
        .isGreaterThanOrEqualTo(SectionWidth.forAvailableWidth(NARROW_SCREEN));
  }
}
