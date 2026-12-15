package micropolisj.subsystem.audio;

import java.io.IOException;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.net.URL;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import micropolisj.foundation.audio.SoundOutput;

/** Plays sounds on the audio device of the computer. */
public final class ClipSoundOutput implements SoundOutput {
  private static final Logger LOG = System.getLogger(ClipSoundOutput.class.getName());

  // the sound system reports the end of a clip on its own thread
  private final Set<Clip> playing = ConcurrentHashMap.newKeySet();

  @Override
  public void stopAll() {
    // stopping a clip lets its listener close and forget it
    playing.forEach(Clip::stop);
  }

  @Override
  @SuppressWarnings("PMD.CloseResource") // the clip closes itself when it has finished
  public void play(URL audioFile) {
    try (AudioInputStream audio = AudioSystem.getAudioInputStream(audioFile)) {
      Clip clip = AudioSystem.getClip();
      clip.addLineListener(event -> {
        if (event.getType().equals(LineEvent.Type.STOP)) {
          event.getLine().close();
          playing.remove(clip);
        }
      });
      clip.open(audio);
      playing.add(clip);
      clip.start();
    } catch (IOException
        | LineUnavailableException
        | UnsupportedAudioFileException
        | IllegalArgumentException e) {
      LOG.log(Level.ERROR, "Cannot play " + audioFile, e);
    }
  }
}
