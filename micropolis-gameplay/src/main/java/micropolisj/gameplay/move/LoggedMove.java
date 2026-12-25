package micropolisj.gameplay.move;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

/**
 * A move and when it happened.
 *
 * @param framesSince the frames since the move before, or since the log began for the first one
 * @param move what the player did
 */
public record LoggedMove(long framesSince, PlayerMove move) {

  /** Refuses a move before the one that came first. */
  public LoggedMove {
    checkArgument(framesSince >= 0, "negative frames: %s", framesSince);
    checkNotNull(move);
  }
}
