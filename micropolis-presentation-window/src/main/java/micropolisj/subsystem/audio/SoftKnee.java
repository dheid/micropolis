package micropolisj.subsystem.audio;

/**
 * Bends what pieces or effects add up to above the knee towards full scale, so that their sum
 * cannot clip. A single piece, mastered to a true peak of at most -1 dBTP, stays below the knee and
 * passes unchanged.
 */
final class SoftKnee {

  private static final float KNEE = 0.9f;
  private static final float ROOM = 1 - KNEE;

  private SoftKnee() {}

  static float limit(float sample) {
    float size = Math.abs(sample);
    if (size <= KNEE) {
      return sample;
    }
    return Math.copySign(KNEE + ROOM * (float) Math.tanh((size - KNEE) / ROOM), sample);
  }
}
