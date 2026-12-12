package micropolisj.gui.audio;

import java.net.URL;

/** Where sounds are played, so that tests can listen without an audio device. */
@FunctionalInterface
interface SoundOutput {
  void play(URL audioFile);
}
