package micropolisj.foundation.audio;

/**
 * What a piece of {@link MusicOutput} reports when it comes to its end by itself. A piece calls
 * nothing once another one was started, or once it was faded out or stopped. Neither does one that
 * cannot be played, so that a caller who plays the next piece on a call cannot loop.
 */
public interface MusicListener {

  /**
   * The piece ends within {@link MusicOutput#CROSSFADE}, so that the next one can overlap it.
   * Called once.
   */
  void endingSoon();

  /** The piece has played to its end. Comes after {@link #endingSoon()}. */
  void ended();
}
