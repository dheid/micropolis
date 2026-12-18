package micropolisj.presentation.client.game;

import micropolisj.presentation.client.loop.SimulationListener;

/** Hears the simulation loop and does nothing, for tests that only pause it. */
final class IgnoredSimulation implements SimulationListener {
  @Override
  public void budgetDue() {
    // nothing waits for the budget in these tests
  }

  @Override
  public void stepped() {
    // nothing shows the steps in these tests
  }

  @Override
  public void shake(int step) {
    // nothing shakes in these tests
  }
}
