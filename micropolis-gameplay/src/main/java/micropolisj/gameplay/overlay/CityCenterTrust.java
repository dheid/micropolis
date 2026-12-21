package micropolisj.gameplay.overlay;

import lombok.Getter;
import lombok.Setter;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;

/**
 * Whether the center of the city was computed from zones and can be trusted as the starting point
 * of a slow move. The layout of #1312 added it to the checkpoints.
 */
public final class CityCenterTrust implements Checkpointed {

  @Getter @Setter private boolean known;

  @Override
  public void sync(StateCursor state) {
    known = state.sync(known);
  }

  /** Lets the next scan with zones set the center directly. */
  public void forget() {
    known = false;
  }
}
