package micropolisj.presentation.client.maplook.light;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class CloudShadeTest {
  @Test
  void noDensityGivesNoShade() {
    assertThat(CloudDrift.shadeOf(0f)).isZero();
  }

  @Test
  void theDensestCloudGivesTheLargestShade() {
    assertThat(CloudDrift.shadeOf(1f)).isEqualTo(CloudDrift.MAX_SHADE);
  }

  @Test
  void aDensityBeyondTheRangeGivesNoMoreThanTheLargestShade() {
    assertThat(CloudDrift.shadeOf(5f)).isEqualTo(CloudDrift.MAX_SHADE);
  }

  @Test
  void aNegativeDensityGivesNoShade() {
    assertThat(CloudDrift.shadeOf(-1f)).isZero();
  }

  @Test
  void theShadeNeverGetsDarkerWhenTheCloudGetsDenser() {
    assertThat(CloudDrift.shadeOf(0.7f)).isGreaterThanOrEqualTo(CloudDrift.shadeOf(0.6f));
  }
}
