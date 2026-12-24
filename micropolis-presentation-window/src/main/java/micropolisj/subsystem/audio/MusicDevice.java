package micropolisj.subsystem.audio;

import java.io.IOException;

/** The audio device that the music and the sounds play on. */
@FunctionalInterface
interface MusicDevice {

  /**
   * Opens a line.
   *
   * @throws IOException if there is no device to play on
   */
  MusicLine open() throws IOException;
}
