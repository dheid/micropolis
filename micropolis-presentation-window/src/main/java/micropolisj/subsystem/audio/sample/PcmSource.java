package micropolisj.subsystem.audio.sample;

/** The decoded samples of one audio file, read from its beginning to its end. */
public interface PcmSource extends AutoCloseable {

  /**
   * Reads the next frames into the target, the left and the right sample of each frame one after
   * the other.
   *
   * @param offset the first frame of the target to write
   * @param frames how many frames fit, at least one
   * @return how many frames were read, at least one, or -1 at the end of the file
   */
  int read(float[] target, int offset, int frames);

  @Override
  void close();
}
