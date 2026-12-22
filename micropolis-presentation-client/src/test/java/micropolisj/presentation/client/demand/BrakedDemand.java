package micropolisj.presentation.client.demand;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.DemandView;
import micropolisj.gameplay.view.DemandBrake;

/** A demand with fixed valves and the given brakes. */
@Getter
@RequiredArgsConstructor
class BrakedDemand implements DemandView {
  private final DemandBrake resBrake;
  private final DemandBrake comBrake;
  private final DemandBrake indBrake;

  @Override
  public int getResValve() {
    return -500;
  }

  @Override
  public int getComValve() {
    return 300;
  }

  @Override
  public int getIndValve() {
    return 0;
  }

  @Override
  public boolean isResCap() {
    return false;
  }

  @Override
  public boolean isComCap() {
    return false;
  }

  @Override
  public boolean isIndCap() {
    return false;
  }

  @Override
  public int getTotalPopulation() {
    return 0;
  }
}
