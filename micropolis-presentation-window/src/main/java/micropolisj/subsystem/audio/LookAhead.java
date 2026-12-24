package micropolisj.subsystem.audio;

import java.time.Duration;
import lombok.Getter;
import micropolisj.subsystem.audio.sample.PcmSource;
import micropolisj.subsystem.audio.sample.StereoAudio;

/**
 * Decodes a source ahead of what is played, so that the end of a piece is known before it is heard,
 * and lets a file that breaks off end without a click.
 */
final class LookAhead implements AutoCloseable {

  private static final int CUT = StereoAudio.frames(Duration.ofMillis(10));

  private final PcmSource source;
  private final float[] ring;
  private final int capacity;
  private int start;
  private int size;

  /** Whether all that is left of the file is decoded. */
  @Getter private boolean exhausted;

  LookAhead(PcmSource source, int capacity) {
    this.source = source;
    this.capacity = capacity;
    this.ring = new float[capacity * StereoAudio.CHANNELS];
  }

  /** Decodes up to so many frames more, as long as there is room. */
  void fill(int frames) {
    int wanted = Math.min(frames, capacity - size);
    while (wanted > 0 && !exhausted) {
      int end = (start + size) % capacity;
      int count = source.read(ring, end, Math.min(wanted, capacity - end));
      if (count < 0) {
        exhausted = true;
        fadeOutTheEnd();
      } else {
        size += count;
        wanted -= count;
      }
    }
  }

  private void fadeOutTheEnd() {
    int frames = Math.min(size, CUT);
    for (int i = 0; i < frames; i++) {
      int sample = (start + size - 1 - i) % capacity * StereoAudio.CHANNELS;
      float gain = (float) i / CUT;
      ring[sample] *= gain;
      ring[sample + 1] *= gain;
    }
  }

  /** Takes up to so many of the decoded frames, and returns how many there were. */
  int read(float[] target, int frames) {
    int count = Math.min(frames, size);
    int first = Math.min(count, capacity - start);
    System.arraycopy(ring, start * StereoAudio.CHANNELS, target, 0, first * StereoAudio.CHANNELS);
    System.arraycopy(
        ring, 0, target, first * StereoAudio.CHANNELS, (count - first) * StereoAudio.CHANNELS);
    start = (start + count) % capacity;
    size -= count;
    return count;
  }

  boolean isFinished() {
    return exhausted && size == 0;
  }

  @Override
  public void close() {
    source.close();
  }
}
