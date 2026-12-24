package micropolisj.presentation.client.music;

/** How far the start of the game has come. */
enum GamePhase {
  /** The window does not show yet, and what is played is not decided. */
  OPENING,
  /** The start dialog asks what to play; the city behind it is only a placeholder. */
  START_DIALOG,
  /** A city is played. */
  GAME
}
