package micropolisj.gameplay.evaluation;

import micropolisj.gameplay.DemandView;
import micropolisj.gameplay.setting.CityRule;

/** How much the citizens complain about housing. */
final class HousingSeverity {
  private static final int MAX_SEVERITY = 255;
  private static final double LAND_VALUE_SHARE = 0.7;

  private HousingSeverity() {}

  /**
   * The land value average times 0.7 as in the original, or with {@link
   * CityRule#HOUSING_FROM_DEMAND} the share of the full residential demand.
   */
  static int severityOf(CityReadings city) {
    if (city.rules().test(CityRule.HOUSING_FROM_DEMAND)) {
      return Math.max(0, city.demand().getResValve()) * MAX_SEVERITY / DemandView.MAX_RES_VALVE;
    }
    return (int) Math.round(city.averages().getLandValueAverage() * LAND_VALUE_SHARE);
  }
}
