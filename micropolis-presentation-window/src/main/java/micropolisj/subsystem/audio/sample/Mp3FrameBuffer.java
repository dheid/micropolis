package micropolisj.subsystem.audio.sample;

import javazoom.jl.decoder.Obuffer;

/**
 * Takes the samples of one MP3 frame from the decoder before it rounds and clips them to 16 bit. A
 * mono file is played on both sides.
 */
final class Mp3FrameBuffer extends Obuffer {

  /** The most frames that an MP3 frame holds. */
  private static final int LARGEST = OBUFFERSIZE / MAXCHANNELS;

  private static final int SUBBAND_SAMPLES = 32;
  private static final float FULL_SCALE = 32_768;

  private final float[] samples = new float[LARGEST * StereoAudio.CHANNELS];
  private final boolean mono;
  private final int[] written = new int[StereoAudio.CHANNELS];

  Mp3FrameBuffer(boolean mono) {
    super();
    this.mono = mono;
  }

  @Override
  public void appendSamples(int channel, float[] decoded) {
    for (int i = 0; i < SUBBAND_SAMPLES; i++) {
      add(channel, decoded[i] / FULL_SCALE);
    }
  }

  @Override
  public void append(int channel, short value) {
    add(channel, value / FULL_SCALE);
  }

  private void add(int channel, float sample) {
    int frame = written[channel];
    written[channel] = frame + 1;
    samples[2 * frame + channel] = sample;
    if (mono) {
      samples[2 * frame + 1] = sample;
    }
  }

  /** How many frames the decoder has written since the last clearing. */
  int getFrames() {
    return written[0];
  }

  /** Copies the frames from the given one on into the target. */
  void copy(int from, float[] target, int offset, int frames) {
    System.arraycopy(
        samples,
        from * StereoAudio.CHANNELS,
        target,
        offset * StereoAudio.CHANNELS,
        frames * StereoAudio.CHANNELS);
  }

  @Override
  public void clear_buffer() {
    written[0] = 0;
    written[1] = 0;
  }

  @Override
  public void write_buffer(int value) {
    // the samples stay here until they are read
  }

  @Override
  public void set_stop_flag() {
    // nothing is played from here
  }

  @Override
  public void close() {
    // holds nothing to release
  }
}
