package micropolisj.presentation.client.maplook.motion;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

/** The flicker is no hazard for people who react to flashes (WCAG 2.3.1). */
class FireFlickerSafetyTest {

  @Test
  void theGlowChangesByLessThanATenthOfTheFullRange() {
    // the glow is added with at most STRENGTH, so the flicker moves it by this much
    assertThat((FireLight.HIGH - FireLight.LOW) * FireLight.STRENGTH).isLessThan(0.1f);
  }

  @Test
  void flickerBrightensNoMoreThanThreeTimesInAnySecond() {
    List<Float> light = FlickerSamples.minuteOfLight(7, 3);
    int window = FlickerSamples.MILLIS_PER_SECOND / FlickerSamples.SAMPLE_MILLIS;
    int most = 0;
    for (int start = 0; start + window < light.size(); start++) {
      most = Math.max(most, peaksIn(light, start, start + window));
    }

    assertThat(most).isLessThanOrEqualTo(3);
  }

  private static int peaksIn(List<Float> light, int from, int to) {
    int peaks = 0;
    for (int i = Math.max(from, 1); i < to; i++) {
      if (light.get(i) > light.get(i - 1) && light.get(i) >= light.get(i + 1)) {
        peaks++;
      }
    }
    return peaks;
  }
}
