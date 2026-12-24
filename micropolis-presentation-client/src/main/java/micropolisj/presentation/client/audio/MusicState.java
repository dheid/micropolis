package micropolisj.presentation.client.audio;

/** What the director of the music waits for. */
enum MusicState {
  /** Nothing to wait for: no piece was started, or the one that plays has no successor. */
  IDLE,
  /** The coming end of the piece. */
  PLAYING,
  /** The end of the piece, after which a silence follows. */
  ENDING,
  /** The end of the silence. */
  RESTING,
  /** That a disaster is over, whose music took the place of the program. */
  GIVING_WAY;

  /** Whether a piece of the program plays. */
  boolean isPieceHeard() {
    return this == PLAYING || this == ENDING;
  }
}
