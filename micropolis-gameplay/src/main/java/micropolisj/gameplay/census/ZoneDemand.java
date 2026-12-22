package micropolisj.gameplay.census;

import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.view.DemandBrake;

/** The kinds of demand, and what can hold each of them back. */
@RequiredArgsConstructor
enum ZoneDemand {
  RESIDENTIAL(DemandBrake.MISSING_STADIUM, DemandBrake.FEW_JOBS),
  COMMERCIAL(DemandBrake.MISSING_AIRPORT, DemandBrake.FEW_CUSTOMERS),
  INDUSTRIAL(DemandBrake.MISSING_SEAPORT, DemandBrake.FEW_WORKERS);

  private final DemandBrake missingBuilding;
  private final DemandBrake market;

  /**
   * The one cause worth acting on: the factors of the demand multiply and one of them dominates
   * (Forrester, Urban Dynamics, 1969).
   *
   * @param capped whether a missing building caps the valve
   */
  DemandBrake brake(int valve, boolean capped, ValvePush push) {
    if (valve > 0) {
      return DemandBrake.NONE;
    }
    if (capped) {
      return missingBuilding;
    }
    double marketPush = ValveMovement.marketPush(push.ratio());
    if (marketPush + push.taxBonus() > 0) {
      return valve < 0 ? DemandBrake.RECOVERING : DemandBrake.NONE;
    }
    if (marketPush < 0 && marketPush <= push.taxBonus()) {
      return market;
    }
    return push.taxBonus() < 0 ? DemandBrake.HIGH_TAXES : DemandBrake.NONE;
  }
}
