package micropolisj.subsystem.audio;

/**
 * Turns the mixed samples into the signed little-endian numbers of the audio line, which is the
 * only place where their precision is cut.
 */
final class PcmEncoder {

  private final int bytesPerSample;
  private final int fullScale;

  PcmEncoder(int bytesPerSample) {
    this.bytesPerSample = bytesPerSample;
    this.fullScale = (1 << (bytesPerSample * Byte.SIZE - 1)) - 1;
  }

  /** Writes the samples into the target and returns how many bytes that are. */
  int encode(float[] samples, byte[] target) {
    int at = 0;
    for (float sample : samples) {
      int value = Math.round(Math.clamp(sample, -1f, 1f) * fullScale);
      for (int i = 0; i < bytesPerSample; i++) {
        target[at] = (byte) (value >> (i * Byte.SIZE));
        at++;
      }
    }
    return at;
  }
}
