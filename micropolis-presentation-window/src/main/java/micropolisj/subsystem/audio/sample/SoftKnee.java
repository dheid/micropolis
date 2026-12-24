package micropolisj.subsystem.audio.sample;

/**
 * Bends what pieces or effects add up to above the knee towards the ceiling, so that their sum
 * never passes it. What stays below the knee passes unchanged.
 *
 * @param knee the size of a sample from which on it is bent, with 1 as full scale
 * @param ceiling the size that no sample passes
 */
public record SoftKnee(float knee, float ceiling) {
  public float limit(float sample) {
    float size = Math.abs(sample);
    if (size <= knee) {
      return sample;
    }
    float room = ceiling - knee;
    return Math.copySign(knee + room * (float) Math.tanh((size - knee) / room), sample);
  }
}
