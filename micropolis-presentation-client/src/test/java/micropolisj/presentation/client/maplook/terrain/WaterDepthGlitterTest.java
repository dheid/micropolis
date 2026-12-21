package micropolisj.presentation.client.maplook.terrain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.Test;

class WaterDepthGlitterTest {
  @Test
  void theGlitterStartsAtZero() {
    assertThat(WaterDepth.glitterPhaseOf(0)).isZero();
  }

  @Test
  void theGlitterIsHalfWayAtHalfAPeriod() {
    assertThat(WaterDepth.glitterPhaseOf(WaterDepth.GLITTER_MILLIS / 2))
        .isCloseTo(0.5f, within(1e-6f));
  }

  @Test
  void theGlitterStartsAgainAfterAPeriod() {
    assertThat(WaterDepth.glitterPhaseOf(WaterDepth.GLITTER_MILLIS + 350))
        .isCloseTo(0.25f, within(1e-6f));
  }

  @Test
  void aNegativeTimeStaysInTheCycle() {
    assertThat(WaterDepth.glitterPhaseOf(-350)).isCloseTo(0.75f, within(1e-6f));
  }
}
