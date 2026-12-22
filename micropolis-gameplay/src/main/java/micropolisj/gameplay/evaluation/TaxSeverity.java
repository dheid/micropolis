package micropolisj.gameplay.evaluation;

import micropolisj.gameplay.economy.TaxAppeal;
import micropolisj.gameplay.setting.CityRule;

/** How much the citizens complain about taxes. */
final class TaxSeverity {
  private static final int SEVERITY_PER_PERCENT = 10;

  private TaxSeverity() {}

  /**
   * The tax rate times 10 as in the original, or with {@link CityRule#FAIR_TAXES_ACCEPTED} only
   * what the rate takes from the demand, which is never more than that.
   */
  static int severityOf(CityReadings city) {
    int tax = city.budget().getCityTax();
    int original = tax * SEVERITY_PER_PERCENT;
    if (!city.rules().test(CityRule.FAIR_TAXES_ACCEPTED)) {
      return original;
    }
    int slowing = -TaxAppeal.bonus(tax, city.gameLevel().getAsInt());
    return Math.clamp(slowing, 0, original);
  }
}
