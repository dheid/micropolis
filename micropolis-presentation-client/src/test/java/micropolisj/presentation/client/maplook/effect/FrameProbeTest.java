package micropolisj.presentation.client.maplook.effect;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** How a layer that sleeps between its frames still finds out how fast the computer is. */
class FrameProbeTest {
  private final PacedDisplay display = new PacedDisplay();

  @Test
  void judgesAFastComputerOnlyByItsDisplayFrames() {
    assertThat(display.run(16, 600_000).getAverages()).isNotEmpty().containsOnly(16.0);
  }

  @Test
  void judgesASlowComputerWithinSeconds() {
    assertThat(display.run(40, 10_000).getAverages()).hasSizeGreaterThan(1).containsOnly(40.0);
  }

  @Test
  void asksForAboutOnePairASecondOnceTheFirstSampleIsDone() {
    int measured = display.run(16, 5000).getDrawn();

    assertThat(display.run(16, 10_000).getDrawn() - measured).isBetween(200, 215);
  }

  @Test
  void measuresAComputerThatBecomesSlow() {
    display.run(16, 5000);

    assertThat(display.run(40, 20_000).getAverages()).contains(40.0);
  }
}
