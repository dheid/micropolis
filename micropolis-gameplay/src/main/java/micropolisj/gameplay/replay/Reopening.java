package micropolisj.gameplay.replay;

import static com.google.common.base.Preconditions.checkNotNull;

import micropolisj.gameplay.CityOptions;
import micropolisj.gameplay.move.ReloadMove;

/**
 * What a saved run goes on with once its city file was opened.
 *
 * @param move the move of having opened the file
 * @param options the options as a replay has them after that move; whatever the game has set beyond
 *     them is a move of its own
 */
public record Reopening(ReloadMove move, CityOptions options) {

  /** Refuses missing values. */
  public Reopening {
    checkNotNull(move);
    checkNotNull(options);
  }
}
