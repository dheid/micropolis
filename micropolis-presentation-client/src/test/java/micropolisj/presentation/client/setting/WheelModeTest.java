package micropolisj.presentation.client.setting;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** The choices for the mouse wheel, which the settings offer in this order. */
class WheelModeTest {

  @Test
  void offersAutomaticZoomAndPan() {
    assertThat(WheelMode.values())
        .containsExactly(WheelMode.AUTOMATIC, WheelMode.ZOOM, WheelMode.PAN);
  }
}
