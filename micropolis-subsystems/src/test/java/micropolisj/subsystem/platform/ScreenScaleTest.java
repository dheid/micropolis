package micropolisj.subsystem.platform;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ScreenScaleTest {

  @ParameterizedTest
  @CsvSource({
    "3840, 2160, 200",
    "2880, 1800, 200",
    "3440, 1440, 100",
    "1920, 1080, 100",
    "1024, 600, 100",
    "7680, 4320, 300",
    "5120, 1440, 100"
  })
  void automaticScaleFollowsTheScreenResolution(int width, int height, int expected) {
    assertThat(ScreenScale.forScreen(width, height)).isEqualTo(expected);
  }

  @ParameterizedTest
  @CsvSource({"96, 100", "120, 100", "144, 200", "192, 200", "72, 100", "480, 300"})
  void automaticScaleFollowsTheDesktopFontResolution(int dpi, int expected) {
    assertThat(ScreenScale.forDpi(dpi)).isEqualTo(expected);
  }

  @ParameterizedTest
  @CsvSource({"100, 1", "125, 1", "175, 1", "200, 2", "250, 2", "300, 3"})
  void java2dEnlargesByWholeFactorsOnly(int percent, int expected) {
    assertThat(ScreenScale.wholeFactor(percent)).isEqualTo(expected);
  }

  @ParameterizedTest
  @CsvSource({"100, 1", "125, 1.25", "175, 1.75", "200, 1", "250, 1.25", "300, 1"})
  void theLookAndFeelAddsTheRest(int percent, float expected) {
    assertThat(ScreenScale.zoomOnTopOfWholeFactor(percent)).isEqualTo(expected);
  }
}
