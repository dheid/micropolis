package micropolisj.subsystem.audio.sample;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class LowPassTest {
  private static final int FRAMES = 4800;

  /** The loudness at the end of a tone of that frequency on the left, after the filter. */
  private static double peak(double hertz, float highs) {
    float[] samples = new float[FRAMES * 2];
    for (int frame = 0; frame < FRAMES; frame++) {
      samples[2 * frame] = (float) Math.sin(2 * Math.PI * hertz * frame / 48_000);
    }
    LowPass.dull(highs, samples);
    double peak = 0;
    for (int i = FRAMES; i < samples.length; i += 2) {
      peak = Math.max(peak, Math.abs(samples[i]));
    }
    return peak;
  }

  @Test
  void takesMostOfAHighTone() {
    assertThat(peak(12_000, 0)).isLessThan(0.1);
  }

  @Test
  void keepsALowTone() {
    assertThat(peak(100, 0)).isGreaterThan(0.95);
  }

  @Test
  void leavesTheShareOfTheHighsThatIsAskedFor() {
    assertThat(peak(12_000, 0.5f)).isBetween(0.45, 0.6);
  }

  @Test
  void doesNotTouchANearSound() {
    float[] samples = {0.5f, -0.5f, -0.5f, 0.5f};
    LowPass.dull(1, samples);

    assertThat(samples).containsExactly(0.5f, -0.5f, -0.5f, 0.5f);
  }

  @Test
  void keepsTheChannelsApart() {
    float[] samples = new float[200];
    for (int i = 0; i < samples.length; i += 2) {
      samples[i] = 0.5f;
    }
    LowPass.dull(0, samples);

    assertThat(samples[199]).isZero();
  }
}
