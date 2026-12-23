package micropolisj.presentation.client.audio;

/** What happened to the game since the music looked at it last, as far as it matters to it. */
enum GameChange {
  NOTHING,
  /** A city replaced the one behind the start dialog. */
  BEGAN,
  /** The player changed the city that is played to the classic mode. */
  LEFT_MODERN
}
