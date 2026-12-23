package micropolisj.subsystem.audio;

import java.io.IOException;
import java.time.Duration;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;

/** The audio device of the computer, at 24 bit where it takes them and at 16 bit otherwise. */
final class JavaSoundMusicDevice implements MusicDevice {

  /** Long enough to bridge a pause of the garbage collector, short enough to follow a slider. */
  private static final int BUFFER_FRAMES = StereoAudio.frames(Duration.ofMillis(100));

  private static final int FINE_BITS = 24;
  private static final int PLAIN_BITS = 16;

  @Override
  public MusicLine open() throws IOException {
    try {
      return openWith(FINE_BITS);
    } catch (LineUnavailableException | IllegalArgumentException e) {
      return openPlain();
    }
  }

  private static MusicLine openPlain() throws IOException {
    try {
      return openWith(PLAIN_BITS);
    } catch (LineUnavailableException | IllegalArgumentException e) {
      throw new IOException("No audio line for the music: " + e.getMessage(), e);
    }
  }

  private static MusicLine openWith(int bits) throws LineUnavailableException {
    AudioFormat format =
        new AudioFormat(
            StereoAudio.SAMPLE_RATE,
            bits,
            StereoAudio.CHANNELS,
            /* signed= */ true,
            /* bigEndian= */ false);
    SourceDataLine line = AudioSystem.getSourceDataLine(format);
    line.open(format, BUFFER_FRAMES * format.getFrameSize());
    return new SourceDataMusicLine(line, bits / Byte.SIZE);
  }
}
