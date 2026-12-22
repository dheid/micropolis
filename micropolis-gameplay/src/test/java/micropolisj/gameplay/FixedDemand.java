package micropolisj.gameplay;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.view.DemandBrake;

/** A demand with the given valves and no caps, to set the demand for a test. */
@RequiredArgsConstructor
final class FixedDemand implements DemandView {
  @Getter private final int resValve;
  @Getter private final int comValve;
  @Getter private final int indValve;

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

  @Override
  public DemandBrake getResBrake() {
    return DemandBrake.NONE;
  }

  @Override
  public DemandBrake getComBrake() {
    return DemandBrake.NONE;
  }

  @Override
  public DemandBrake getIndBrake() {
    return DemandBrake.NONE;
  }
}
