package micropolisj.gui.audio;

import java.io.IOException;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.net.URL;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

/** Plays sounds on the audio device of the computer. */
public final class ClipSoundOutput implements SoundOutput {
  private static final Logger LOG = System.getLogger(ClipSoundOutput.class.getName());

  @Override
  @SuppressWarnings("PMD.CloseResource") // the clip closes itself when it has finished
  public void play(URL audioFile) {
    try (AudioInputStream audio = AudioSystem.getAudioInputStream(audioFile)) {
      Clip clip = AudioSystem.getClip();
      clip.addLineListener(event -> {
        if (event.getType().equals(LineEvent.Type.STOP)) {
          event.getLine().close();
        }
      });
      clip.open(audio);
      clip.start();
    } catch (IOException
        | LineUnavailableException
        | UnsupportedAudioFileException
        | IllegalArgumentException e) {
      LOG.log(Level.ERROR, "Cannot play " + audioFile, e);
    }
  }
}
