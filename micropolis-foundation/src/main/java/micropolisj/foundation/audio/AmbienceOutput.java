package micropolisj.foundation.audio;

import java.net.URL;
import java.time.Duration;
import java.util.List;

/**
 * Where the ambience of the city is played: a few loops at levels that change softly, and single
 * sounds among them. A front end implements it with its audio device.
 *
 * <p>Every call returns at once, because the files are read and decoded elsewhere, and every change
 * of the loudness is a ramp, so that nothing clicks. Levels are factors of the amplitude. The
 * ambience steps back by itself while a warning or a disaster is heard, and its loops while a
 * single sound is, so that all of it together is never louder than one loop at level 1. All calls
 * come from one thread.
 */
public interface AmbienceOutput {
  /**
   * Fades to exactly these loops at their levels: one that is new fades in as soon as it is
   * decoded, one that is not named any more fades out and is dropped from memory.
   */
  void playLoops(List<AmbientLoop> loops, Duration fade);

  /** Plays a single sound from its place, unless the others leave it no room. */
  void playOnce(URL file, float level, SoundPlacement placement);

  /**
   * Plays a single sound that moves across while it is heard, such as a car that passes: it starts
   * at the pan of its placement and ends at {@code endPan}.
   */
  void playPassing(URL file, float level, SoundPlacement placement, float endPan);

  /** Sets the volume that the player chose, from 0 to 1. It is heard at once. */
  void setVolume(double volume);

  /** Lowers the ambience until it is called again with 1, for example while a dialog is open. */
  void soften(double level);

  /** Fades out everything and drops it, single sounds too. */
  void fadeOut(Duration length);
}
