package micropolisj.subsystem.audio;

import javax.sound.sampled.SourceDataLine;

/** A line of the sound system of Java. */
final class SourceDataMusicLine implements MusicLine {

  private final SourceDataLine line;
  private final PcmEncoder encoder;
  private final int bytesPerSample;
  private byte[] bytes = new byte[0];

  SourceDataMusicLine(SourceDataLine line, int bytesPerSample) {
    this.line = line;
    this.encoder = new PcmEncoder(bytesPerSample);
    this.bytesPerSample = bytesPerSample;
  }

  @Override
  public void write(float... samples) {
    if (bytes.length < samples.length * bytesPerSample) {
      bytes = new byte[samples.length * bytesPerSample];
    }
    int length = encoder.encode(samples, bytes);
    line.start();
    line.write(bytes, 0, length);
  }

  @Override
  public void halt() {
    pushOut();
    line.stop();
    line.flush();
  }

  @Override
  public void close() {
    pushOut();
    line.close();
  }

  /**
   * Writes a buffer of silence: once that fits, all the sound before it has left the buffer. The
   * drain of the line would take a second, in which nothing could go on.
   */
  private void pushOut() {
    byte[] silence = new byte[line.getBufferSize()];
    line.write(silence, 0, silence.length);
  }
}
