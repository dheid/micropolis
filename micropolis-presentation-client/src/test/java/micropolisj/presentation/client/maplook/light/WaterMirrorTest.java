package micropolisj.presentation.client.maplook.light;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.Comparator;
import org.junit.jupiter.api.Test;

class WaterMirrorTest {
  private static final float EPSILON = 1e-5f;

  @Test
  void aReflectionReachesThreeTiles() {
    assertThat(WaterMirror.REACH_TILES).isEqualTo(3f);
  }

  @Test
  void theWeightsSumToTheLargestStrength() {
    float sum = 0f;
    for (float weight : WaterMirror.weights()) {
      sum += weight;
    }

    assertThat(sum).isCloseTo(WaterMirror.MAX_MIRROR, within(EPSILON));
  }

  @Test
  void thereIsOneWeightForEveryStep() {
    assertThat(WaterMirror.weights()).hasSize(WaterMirror.MIRROR_STEPS);
  }

  @Test
  void theWeightsFallWithTheDistance() {
    assertThat(WaterMirror.weights()).isSortedAccordingTo(Comparator.reverseOrder());
  }

  @Test
  void theWeightsStayPositive() {
    assertThat(WaterMirror.weights()[WaterMirror.MIRROR_STEPS - 1]).isPositive();
  }

  @Test
  void theWeightsAreACopy() {
    WaterMirror.weights()[0] = 0f;

    assertThat(WaterMirror.weights()[0]).isPositive();
  }

  @Test
  void theFramesComeTenTimesASecond() {
    assertThat(WaterMirror.MIRROR_FRAMES_PER_SECOND).isEqualTo(10);
  }
}
