package micropolisj.subsystem.audio;

/** An open line of an audio device, which plays what is written to it. */
interface MusicLine extends AutoCloseable {

  /**
   * Plays the frames, left and right samples in turn; blocks while the device is busy with more.
   */
  void write(float... samples);

  /** Plays out what was written and rests until the next write. */
  void halt();

  /** Plays out what was written and gives the device back. */
  @Override
  void close();
}
