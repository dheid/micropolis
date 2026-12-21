package micropolisj.presentation.client.maplook.effect;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.Test;

/** The pulse of the glowing preview of a tool. */
class PreviewPulseTest {
  private static final float TOLERANCE = 0.001f;

  @Test
  void isBrightestAtTheStartOfThePeriod() {
    assertThat(PreviewGlow.opacityAt(0)).isCloseTo(PreviewGlow.HIGH, within(TOLERANCE));
  }

  @Test
  void isDimmestInTheMiddleOfThePeriod() {
    assertThat(PreviewGlow.opacityAt(PreviewGlow.PERIOD_MILLIS / 2))
        .isCloseTo(PreviewGlow.LOW, within(TOLERANCE));
  }

  @Test
  void isBrightestAgainAfterOnePeriod() {
    assertThat(PreviewGlow.opacityAt(PreviewGlow.PERIOD_MILLIS))
        .isCloseTo(PreviewGlow.HIGH, within(TOLERANCE));
  }

  @Test
  void staysBetweenTheTwoBoundsAtAQuarterOfThePeriod() {
    assertThat(PreviewGlow.opacityAt(PreviewGlow.PERIOD_MILLIS / 4))
        .isBetween(PreviewGlow.LOW, PreviewGlow.HIGH);
  }

  @Test
  void staysBetweenTheTwoBoundsForANegativeTime() {
    assertThat(PreviewGlow.opacityAt(-1)).isBetween(PreviewGlow.LOW, PreviewGlow.HIGH);
  }

  @Test
  void staysBetweenTheTwoBoundsForALongTime() {
    assertThat(PreviewGlow.opacityAt(Integer.MAX_VALUE))
        .isBetween(PreviewGlow.LOW, PreviewGlow.HIGH);
  }
}
