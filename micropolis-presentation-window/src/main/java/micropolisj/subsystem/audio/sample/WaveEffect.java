package micropolisj.subsystem.audio.sample;

import java.io.IOException;
import java.net.URL;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.ShortBuffer;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.UnsupportedAudioFileException;

/** A sound effect in a WAV file, which the JDK converts to the format of the mixer. */
public final class WaveEffect {
  private static final int BITS = 16;
  private static final float FULL_SCALE = 1 << (BITS - 1);

  private WaveEffect() {}

  /**
   * The samples of the whole sound at 48 kHz, the left and the right one of each frame in turn.
   *
   * @throws IOException if the file cannot be read, or is no sound that the JDK can convert
   */
  public static float[] decode(URL file) throws IOException {
    try (AudioInputStream source = AudioSystem.getAudioInputStream(file);
        // compressed sounds first have to become plain numbers before their rate can change
        AudioInputStream plain =
            AudioSystem.getAudioInputStream(
                format(source.getFormat().getSampleRate(), source.getFormat().getChannels()),
                source);
        AudioInputStream mixed =
            AudioSystem.getAudioInputStream(
                format(StereoAudio.SAMPLE_RATE, StereoAudio.CHANNELS), plain)) {
      ShortBuffer numbers =
          ByteBuffer.wrap(mixed.readAllBytes()).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer();
      float[] samples = new float[numbers.remaining()];
      for (int i = 0; i < samples.length; i++) {
        samples[i] = numbers.get(i) / FULL_SCALE;
      }
      return samples;
    } catch (UnsupportedAudioFileException | IllegalArgumentException e) {
      throw new IOException("Cannot decode " + file, e);
    }
  }

  private static AudioFormat format(float rate, int channels) {
    return new AudioFormat(rate, BITS, channels, /* signed= */ true, /* bigEndian= */ false);
  }
}
