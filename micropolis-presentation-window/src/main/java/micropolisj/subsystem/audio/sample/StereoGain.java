package micropolisj.subsystem.audio.sample;

/** By how much the samples of the left and of the right channel are multiplied. */
public record StereoGain(float left, float right) {
  /**
   * The gains of a sound of that level and pan, from -1 (left) to 1 (right). The pan follows the
   * law of constant power, scaled so that the middle plays the sound as it is: with the angle (pan
   * + 1) * pi / 4 the left channel gets sqrt(2) * cos(angle) and the right one sqrt(2) *
   * sin(angle). The squares of the two add up to 2 everywhere, so a mono sound is as loud wherever
   * it is, and in the middle both are 1, so a stereo sound keeps its channels.
   */
  public static StereoGain panned(float level, float pan) {
    double angle = (pan + 1) * Math.PI / 4;
    double scaled = level * Math.sqrt(2);
    return new StereoGain((float) (scaled * Math.cos(angle)), (float) (scaled * Math.sin(angle)));
  }

  /** The power that both channels have together, 1 being that of the sound as it is. */
  public double power() {
    return (left * left + right * right) / 2;
  }
}
