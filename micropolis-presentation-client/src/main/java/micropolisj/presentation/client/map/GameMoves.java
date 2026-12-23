package micropolisj.presentation.client.map;

/**
 * Tells the moves of the view that the game makes by itself apart from those of the player, for
 * those who care who moved the map. A move made through {@link #make} is one of the game.
 */
public final class GameMoves {
  private int running;

  /** Runs a move of the view that the player did not ask for as such. */
  public void make(Runnable move) {
    running++;
    try {
      move.run();
    } finally {
      running--;
    }
  }

  /** Whether a move of the game is under way. */
  public boolean isMaking() {
    return running > 0;
  }
}
