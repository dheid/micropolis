package micropolisj.gameplay.power;

import lombok.Getter;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;
import micropolisj.gameplay.view.PowerSupply;

/** Adds up the capacity and the use of the grids of one distribution. */
public final class PowerTally implements PowerSupply, Checkpointed {
  private static final int PERCENT = 100;

  @Getter private int powerCapacity;
  @Getter private int powerUse;
  @Getter private int powerUsePercent;

  /** Forgets the grids, before the next distribution or for a checkpoint without the values. */
  public void clear() {
    powerCapacity = 0;
    powerUse = 0;
    powerUsePercent = 0;
  }

  /**
   * Adds a grid.
   *
   * @param left the capacity the walk did not use, negative if the capacity did not suffice
   */
  public void add(int capacity, int left) {
    if (capacity > 0) {
      int use = capacity - Math.max(left, 0);
      powerCapacity += capacity;
      powerUse += use;
      powerUsePercent = Math.max(powerUsePercent, use * PERCENT / capacity);
    }
  }

  @Override
  public void sync(StateCursor state) {
    powerCapacity = state.sync(powerCapacity);
    powerUse = state.sync(powerUse);
    powerUsePercent = state.sync(powerUsePercent);
  }
}
