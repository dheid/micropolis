package micropolisj.presentation.client.music;

/** The pieces that belong together: what plays depends on the game and on the player's choices. */
enum Soundtrack {
  /** A city in the classic mode, as long as the player has not switched its music on. */
  SILENCE,
  /** The music of the start dialog. */
  START,
  /** The pieces of the classic mode, in turn. */
  CLASSIC,
  /** The pieces that follow the class of the city and the time of day. */
  MODERN
}
