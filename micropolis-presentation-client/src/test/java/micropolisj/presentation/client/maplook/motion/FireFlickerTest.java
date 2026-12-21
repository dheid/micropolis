package micropolisj.presentation.client.maplook.motion;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

/** How a fire flickers. */
class FireFlickerTest {
  @Test
  void flickerStaysBetweenLowAndHigh() {
    assertThat(FlickerSamples.minuteOfLight(7, 3))
        .allMatch(value -> value >= FireLight.LOW && value <= FireLight.HIGH);
  }

  @Test
  void flickerReachesNearlyTheWholeRange() {
    List<Float> light = FlickerSamples.minuteOfLight(7, 3);
    float range = Collections.max(light) - Collections.min(light);

    assertThat(range).isGreaterThan((FireLight.HIGH - FireLight.LOW) * 0.8f);
  }

  @Test
  void neighboringFiresDoNotFlickerInStep() {
    assertThat(FireLight.flicker(7, 3, 500)).isNotEqualTo(FireLight.flicker(8, 3, 500));
  }

  @Test
  void aFireFlickersOverTime() {
    assertThat(FireLight.flicker(7, 3, 0)).isNotEqualTo(FireLight.flicker(7, 3, 400));
  }

  @Test
  void theSameMomentFlickersTheSameEveryTime() {
    assertThat(FireLight.flicker(7, 3, 1234)).isEqualTo(FireLight.flicker(7, 3, 1234));
  }
}
