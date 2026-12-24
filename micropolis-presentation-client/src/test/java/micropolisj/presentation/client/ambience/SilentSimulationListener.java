package micropolisj.presentation.client.ambience;

import micropolisj.presentation.client.loop.SimulationListener;

/** Shows nothing of the steps of the simulation. */
final class SilentSimulationListener implements SimulationListener {
  @Override
  public void budgetDue() {
    // no budget is shown
  }

  @Override
  public void stepped() {
    // no city is shown
  }

  @Override
  public void shake(int step) {
    // nothing shakes
  }
}
