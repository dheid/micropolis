package micropolisj.subsystem.audio;

import java.io.IOException;
import java.time.Duration;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;
import lombok.Getter;
import micropolisj.subsystem.audio.sample.StereoAudio;

/** The audio device of the computer, at 24 bit where it takes them and at 16 bit otherwise. */
final class JavaSoundMusicDevice implements MusicDevice {

  /** Long enough to bridge a pause of the garbage collector, short enough to follow a slider. */
  private static final Duration MUSIC_BUFFER = Duration.ofMillis(100);

  /**
   * A sound added to one that plays is heard only after what the line already holds, and the hand
   * expects an answer at once while it drags a road. A dropout of a short effect costs less than
   * one of the music.
   */
  private static final Duration EFFECT_BUFFER = Duration.ofMillis(40);

  private static final int FINE_BITS = 24;
  private static final int PLAIN_BITS = 16;

  @Getter private final int bufferFrames;

  private JavaSoundMusicDevice(Duration buffer) {
    this.bufferFrames = StereoAudio.frames(buffer);
  }

  static JavaSoundMusicDevice forMusic() {
    return new JavaSoundMusicDevice(MUSIC_BUFFER);
  }

  static JavaSoundMusicDevice forEffects() {
    return new JavaSoundMusicDevice(EFFECT_BUFFER);
  }

  @Override
  public MusicLine open() throws IOException {
    try {
      return openWith(FINE_BITS);
    } catch (LineUnavailableException | IllegalArgumentException e) {
      return openPlain();
    }
  }

  private MusicLine openPlain() throws IOException {
    try {
      return openWith(PLAIN_BITS);
    } catch (LineUnavailableException | IllegalArgumentException e) {
      throw new IOException("No audio line for the music: " + e.getMessage(), e);
    }
  }

  private MusicLine openWith(int bits) throws LineUnavailableException {
    AudioFormat format =
        new AudioFormat(
            StereoAudio.SAMPLE_RATE,
            bits,
            StereoAudio.CHANNELS,
            /* signed= */ true,
            /* bigEndian= */ false);
    SourceDataLine line = AudioSystem.getSourceDataLine(format);
    line.open(format, bufferFrames * format.getFrameSize());
    return new SourceDataMusicLine(line, bits / Byte.SIZE);
  }
}
