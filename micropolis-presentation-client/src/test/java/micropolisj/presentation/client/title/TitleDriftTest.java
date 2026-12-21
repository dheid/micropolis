package micropolisj.presentation.client.title;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** When the view over the title city drifts and when it stands still. */
class TitleDriftTest {
  private static final TitleDrift LIVELY =
      new TitleDrift(
          /* gpu= */ true,
          /* reducedMotion= */ false,
          /* batterySaving= */ false,
          /* watched= */ true);

  @Test
  void driftsWhenNothingSpeaksAgainstIt() {
    assertThat(LIVELY.isDrifting()).isTrue();
  }

  @Test
  void standsStillWithReducedMotion() {
    assertThat(LIVELY.withReducedMotion(true).isDrifting()).isFalse();
  }

  @Test
  void standsStillWhileSavingBattery() {
    assertThat(LIVELY.withBatterySaving(true).isDrifting()).isFalse();
  }

  @Test
  void standsStillWithoutAGpu() {
    assertThat(LIVELY.withGpu(false).isDrifting()).isFalse();
  }

  @Test
  void standsStillWhileNobodyWatches() {
    assertThat(LIVELY.withWatched(false).isDrifting()).isFalse();
  }
}
