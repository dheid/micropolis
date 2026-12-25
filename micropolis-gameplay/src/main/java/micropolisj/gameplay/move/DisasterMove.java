package micropolisj.gameplay.move;

import static com.google.common.base.Preconditions.checkNotNull;

import micropolisj.gameplay.Disaster;

/** The player ordered a disaster, whether or not the city had what it takes. */
public record DisasterMove(Disaster disaster) implements PlayerMove {

  /** Refuses a move without its disaster. */
  public DisasterMove {
    checkNotNull(disaster);
  }
}
