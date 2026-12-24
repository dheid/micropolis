package micropolisj.subsystem.audio.sample;

import java.io.IOException;
import java.net.URL;
import java.time.Duration;

/**
 * The part of an MP3 file that is repeated without a seam. MP3 distorts the start and the end of a
 * file, so {@code tools/sounds} puts the end of the loop before it and its start after it, and
 * makes it a whole number of tenths of a second long, which tells how much the last frame of the
 * file is padded ({@code docs/SOUNDS.md}, "Files").
 */
public final class LoopFile {
  /** The run-in, the run-out and the unit of the length. */
  private static final int TENTH_FRAMES = StereoAudio.frames(Duration.ofMillis(100));

  private static final float FULL_SCALE = Short.MAX_VALUE;

  private LoopFile() {}

  /**
   * The samples of the loop, the left and the right one of each frame one after the other, in 16
   * bits, because a loop stays in memory for as long as it plays.
   *
   * @throws IOException if the file cannot be read, or holds no loop
   */
  public static short[] decode(URL file) throws IOException {
    float[] decoded = Mp3Effect.decode(file);
    int frames = decoded.length / StereoAudio.CHANNELS;
    int length = (frames - 2 * TENTH_FRAMES) / TENTH_FRAMES * TENTH_FRAMES;
    if (length <= 0) {
      throw new IOException("Too short for a loop: " + file);
    }
    short[] samples = new short[length * StereoAudio.CHANNELS];
    for (int i = 0; i < samples.length; i++) {
      float sample = decoded[TENTH_FRAMES * StereoAudio.CHANNELS + i];
      samples[i] = (short) Math.round(Math.clamp(sample, -1, 1) * FULL_SCALE);
    }
    return samples;
  }
}
