package micropolisj.presentation.client.status;

import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.simulation.SimulationTime;

/** A clock that stands at one city time. */
@RequiredArgsConstructor
final class FixedCityTime implements SimulationTime {
  private final int cityTime;

  @Override
  public int getCityTime() {
    return cityTime;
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
