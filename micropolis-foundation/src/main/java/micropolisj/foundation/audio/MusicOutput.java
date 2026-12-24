package micropolisj.foundation.audio;

import java.net.URL;
import java.time.Duration;
import java.util.List;

/**
 * Where music is played: long pieces that fade softly into each other. A front end implements it
 * with its audio device or with the player of its platform.
 *
 * <p>A piece is one audio file, or several layers of the same length that play in step. Every call
 * returns at once, because the files are read elsewhere, and every change of the loudness is a
 * ramp, so that nothing clicks. Levels are factors of the amplitude from 0 (silent) to 1 (as
 * recorded); the volume, the softening, the dip and the layer levels multiply each other. All calls
 * come from one thread, which is also the one that the {@link MusicListener} is called on.
 */
public interface MusicOutput extends AutoCloseable {

  /**
   * The usual length of a crossfade between two pieces, and how long before its end a piece calls
   * {@link MusicListener#endingSoon()}.
   */
  Duration CROSSFADE = Duration.ofSeconds(8);

  /** The usual length of a fade-out when the music is switched off. */
  Duration SWITCH_OFF = Duration.ofSeconds(2);

  /**
   * Starts a piece at its beginning and fades it in with equal power. A piece that still plays is
   * left alone, so that its end and its reverb ring out under the new one; a caller that wants it
   * gone calls {@link #fadeOut} first. At most one older piece goes on like that: a third one fades
   * out the oldest quickly.
   *
   * @param layers the audio file of the piece, or the files of its layers
   */
  void play(List<URL> layers, Duration fadeIn, MusicListener listener);

  /**
   * Fades out what plays, with equal power, and discards it, so that its listener is not called any
   * more. A piece that already fades out does not take longer than before.
   */
  void fadeOut(Duration length);

  /**
   * Discards what plays at once, with no more than the few milliseconds of fade against a click.
   */
  void stop();

  /**
   * Fades out and holds the place until {@link #resume}; a piece started meanwhile waits there too.
   */
  void pause(Duration fade);

  /** Goes on where {@link #pause} held the music, and fades it in again. */
  void resume(Duration fade);

  /** Sets the volume that the player chose. It is heard at once. */
  void setVolume(double volume);

  /** Lowers the music until it is called again with 1, for example while the game is paused. */
  void soften(double level, Duration fade);

  /**
   * Lowers the music for a moment, for example below a signal: it fades to the level, holds it and
   * fades back over the same time. A piece that starts after a silence is not lowered any more.
   */
  void dip(double level, Duration fade, Duration hold);

  /**
   * Sets the level of each layer of the piece started last, in the order of its files. A piece of
   * one file ignores it, so that it always plays in full.
   */
  void setLayerLevels(List<Double> levels, Duration fade);

  /** Ends the music and its thread. Later calls do nothing. */
  @Override
  void close();
}
