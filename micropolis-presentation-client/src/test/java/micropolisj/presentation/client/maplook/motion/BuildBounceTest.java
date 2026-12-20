package micropolisj.presentation.client.maplook.motion;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** The scale of the bounce of a new or cleared building over time. */
class BuildBounceTest {

  @Test
  void startsSmall() {
    assertThat(BuildBounce.scaleAt(0)).isEqualTo(BuildBounce.START_SCALE);
  }

  @Test
  void overshootsInBetween() {
    assertThat(BuildBounce.scaleAt(BuildBounce.BOUNCE_MILLIS / 2)).isGreaterThan(1f);
  }

  @Test
  void neverExceedsThePeak() {
    assertThat(BuildBounce.scaleAt(BuildBounce.BOUNCE_MILLIS / 2))
        .isLessThanOrEqualTo(BuildBounce.PEAK_SCALE);
  }

  @Test
  void endsAtExactlyOneWhenTheTimeIsUp() {
    assertThat(BuildBounce.scaleAt(BuildBounce.BOUNCE_MILLIS)).isEqualTo(1f);
  }

  @Test
  void staysAtOneAfterwards() {
    assertThat(BuildBounce.scaleAt(10 * BuildBounce.BOUNCE_MILLIS)).isEqualTo(1f);
  }

  @Test
  void settlesBackBelowThePeakBeforeTheEnd() {
    assertThat(BuildBounce.scaleAt(BuildBounce.BOUNCE_MILLIS - 10))
        .isLessThan(BuildBounce.scaleAt(BuildBounce.BOUNCE_MILLIS / 2));
  }
}
