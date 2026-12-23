package micropolisj.presentation.client.audio;

/** What happened to the game since the music looked at it last, as far as it matters to it. */
enum GameChange {
  NOTHING,
  /** A city replaced the one behind the start dialog. */
  BEGAN,
  /**
   * The player changed the mode of the city that is played, or a setting, so that it has others.
   */
  OTHER_MUSIC
}
