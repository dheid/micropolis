package micropolisj.subsystem.platform;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.setting.UiScale;
import org.junit.jupiter.api.Test;

class AutomaticDisplayScalingTest {

  private final FakeDisplay display = new FakeDisplay();

  @Test
  void usesThePrimaryScreen() {
    display.screens(
        "DP-1 connected 1920x1080+3840+0 (normal) 600mm x 330mm",
        "HDMI-1 connected primary 3840x2160+0+0 (normal) 800mm x 330mm");

    assertThat(display.applied(UiScale.AUTOMATIC)).contains("2.0");
  }

  @Test
  void usesTheFirstScreenWithoutPrimary() {
    display.screens(FakeDisplay.FOUR_K);

    assertThat(display.applied(UiScale.AUTOMATIC)).contains("2.0");
  }

  @Test
  void prefersTheDesktopSetting() {
    display.fontDpi(288);
    display.screens(FakeDisplay.FOUR_K);

    assertThat(display.applied(UiScale.AUTOMATIC)).contains("3.0");
  }

  @Test
  void trustsTheScreenIfTheDesktopIsNotScaled() {
    display.fontDpi(96);
    display.screens(FakeDisplay.FOUR_K);

    assertThat(display.applied(UiScale.AUTOMATIC)).contains("2.0");
  }

  @Test
  void leavesAnOrdinaryScreenAlone() {
    display.screens("DP-1 connected 1920x1080+0+0 (normal) 600mm x 330mm");

    assertThat(display.applied(UiScale.AUTOMATIC)).isEmpty();
  }

  @Test
  void doesNothingWithoutScreenInformation() {
    assertThat(display.applied(UiScale.AUTOMATIC)).isEmpty();
  }
}
