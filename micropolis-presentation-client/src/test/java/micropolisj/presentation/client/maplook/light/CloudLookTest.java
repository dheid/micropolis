package micropolisj.presentation.client.maplook.light;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class CloudLookTest {
  @Test
  void cloudsAreWhiteInTheFullSun() {
    assertThat(Altitude.brightnessOf(1f)).isEqualTo(1f);
  }

  @Test
  void cloudsAreDarkerThanDayAtNight() {
    assertThat(Altitude.brightnessOf(0f)).isLessThan(0.5f);
  }

  @Test
  void cloudsAreVisibleAtNight() {
    assertThat(Altitude.brightnessOf(0f)).isPositive();
  }

  @Test
  void cloudsAreFullyOpaqueInTheFullSun() {
    assertThat(Altitude.opacityOf(1f)).isEqualTo(1f);
  }

  @Test
  void cloudsAreFainterAtNight() {
    assertThat(Altitude.opacityOf(0f)).isBetween(0.1f, 0.9f);
  }

  @Test
  void theHazeIsAtMostATenth() {
    assertThat(Altitude.MAX_HAZE).isEqualTo(0.1f);
  }

  @Test
  void theCloudsNeverHideTheMapCompletely() {
    assertThat(Altitude.MAX_CLOUD_OPACITY).isLessThan(1f);
  }
}
