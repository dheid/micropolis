package micropolisj.subsystem.audio;

import java.time.Duration;
import java.util.Arrays;
import lombok.RequiredArgsConstructor;
import micropolisj.subsystem.audio.sample.StereoAudio;

/** Lets a mixer play into memory and keeps what it wrote. */
@RequiredArgsConstructor
final class MixerRun {

  static final int BLOCK = 480;

  private final MusicMixer mixer;
  private float[] written = new float[0];

  MixerRun play(Duration length) {
    int blocks = (StereoAudio.frames(length) + BLOCK - 1) / BLOCK;
    float[] block = new float[BLOCK * 2];
    int at = written.length;
    written = Arrays.copyOf(written, at + blocks * block.length);
    for (int i = 0; i < blocks; i++) {
      mixer.mix(block);
      System.arraycopy(block, 0, written, at + i * block.length, block.length);
    }
    return this;
  }

  /** Every frame so far of the left (0) or right (1) channel. */
  float[] channel(int channel) {
    float[] samples = new float[written.length / 2];
    for (int i = 0; i < samples.length; i++) {
      samples[i] = written[i * 2 + channel];
    }
    return samples;
  }

  /** The largest step from one frame of the left channel to the next, which a click would raise. */
  double largestStep() {
    float[] samples = channel(0);
    double largest = 0;
    for (int i = 1; i < samples.length; i++) {
      largest = Math.max(largest, Math.abs(samples[i] - samples[i - 1]));
    }
    return largest;
  }

  double last() {
    return written[written.length - 2];
  }
}
