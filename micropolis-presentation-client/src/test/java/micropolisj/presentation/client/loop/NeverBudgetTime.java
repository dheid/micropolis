package micropolisj.presentation.client.loop;

import micropolisj.gameplay.simulation.SimulationTime;

/** A clock that never reports budget time, so that a tick is not cut short. */
final class NeverBudgetTime implements SimulationTime {
  @Override
  public int getCityTime() {
    return 0;
  }

  @Override
  public long getFrames() {
    return 0;
  }

  @Override
  public int getAcycle() {
    return 0;
  }

  @Override
  public boolean isBudgetTime() {
    return false;
  }
}
