package micropolisj.subsystem.audio;

import java.io.IOException;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;

/**
 * The line of the device, opened when the first sound is due. A computer without an audio device is
 * no error of the game, so it is only warned of.
 */
@RequiredArgsConstructor
final class DeviceLine implements AutoCloseable {
  private static final Logger LOG = System.getLogger(DeviceLine.class.getName());

  private final MusicDevice device;
  private @Nullable MusicLine line;
  private boolean sounding;

  /** Opens the line if it is not open yet, and returns whether it is. */
  boolean open() {
    if (line == null) {
      try {
        line = device.open();
      } catch (IOException e) {
        LOG.log(Level.WARNING, "Cannot play music: " + e.getMessage());
      }
    }
    return line != null;
  }

  void write(float... samples) {
    if (line != null) {
      line.write(samples);
      sounding = true;
    }
  }

  /** Rests the line, once until the next write. */
  void halt() {
    if (line != null && sounding) {
      line.halt();
      sounding = false;
    }
  }

  @Override
  public void close() {
    if (line != null) {
      line.close();
    }
  }
}
