package micropolisj.subsystem.audio.sample;

/**
 * Takes the high frequencies from a sound, as distance does: a one-pole low-pass, the plainest
 * filter there is, is enough for a sound that is only meant to seem far away.
 */
public final class LowPass {
  private static final float UNTOUCHED = 1;
  private static final double CUTOFF_HERTZ = 1000;
  private static final float SMOOTHING =
      (float) (1 - Math.exp(-2 * Math.PI * CUTOFF_HERTZ / StereoAudio.SAMPLE_RATE));

  private LowPass() {}

  /**
   * Keeps of what lies above the cutoff the share {@code highs}, from 0 to 1, in the samples of a
   * stereo sound, which are changed in place.
   */
  public static void dull(float highs, float... samples) {
    // a near sound is not touched
    if (highs >= UNTOUCHED) {
      return;
    }
    for (int channel = 0; channel < StereoAudio.CHANNELS; channel++) {
      float low = 0;
      for (int i = channel; i < samples.length; i += StereoAudio.CHANNELS) {
        low += SMOOTHING * (samples[i] - low);
        samples[i] = low + highs * (samples[i] - low);
      }
    }
  }
}
