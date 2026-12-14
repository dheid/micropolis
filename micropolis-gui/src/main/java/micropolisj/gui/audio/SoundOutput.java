package micropolisj.gui.audio;

import java.net.URL;

/** Where sounds are played, so that tests can listen without an audio device. */
interface SoundOutput {
  void play(URL audioFile);

  /** Silences whatever is playing. */
  void stopAll();
}
