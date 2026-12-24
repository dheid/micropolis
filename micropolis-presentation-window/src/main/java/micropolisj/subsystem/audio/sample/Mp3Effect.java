package micropolisj.subsystem.audio.sample;

import java.io.IOException;
import java.net.URL;
import java.util.Arrays;

/** A sound effect in an MP3 file, which is short enough to be decoded as a whole into a clip. */
public final class Mp3Effect {
  /**
   * The silence before the sound in a file without a Xing header: 576 samples of the LAME encoder
   * and 529 of the decoder, left out so that the sound begins at once.
   */
  private static final int DELAY_FRAMES = 576 + 529;

  private Mp3Effect() {}

  /**
   * The samples of the whole sound, the left and the right one of each frame one after the other.
   *
   * @throws IOException if the file cannot be read, or is no MP3 file of 48 kHz
   */
  public static float[] decode(URL file) throws IOException {
    try (Mp3PcmSource source = Mp3PcmSource.open(file)) {
      float[] samples = new float[StereoAudio.SAMPLE_RATE * StereoAudio.CHANNELS];
      int frames = 0;
      int count = 0;
      while (count >= 0) {
        frames += count;
        if (frames * StereoAudio.CHANNELS == samples.length) {
          samples = Arrays.copyOf(samples, 2 * samples.length);
        }
        count = source.read(samples, frames, samples.length / StereoAudio.CHANNELS - frames);
      }
      return Arrays.copyOfRange(
          samples,
          Math.min(DELAY_FRAMES, frames) * StereoAudio.CHANNELS,
          frames * StereoAudio.CHANNELS);
    }
  }
}
