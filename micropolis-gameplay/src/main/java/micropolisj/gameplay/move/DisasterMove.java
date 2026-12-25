package micropolisj.gameplay.move;

import static com.google.common.base.Preconditions.checkNotNull;

import micropolisj.gameplay.Disaster;

/**
 * The player ordered a disaster, whether or not the city had what it takes. It is noted before the
 * disaster strikes, so that a {@link DisasterCaptureMove} follows it.
 */
public record DisasterMove(Disaster disaster) implements PlayerMove {

  /** Refuses a move without its disaster. */
  public DisasterMove {
    checkNotNull(disaster);
  }
}
