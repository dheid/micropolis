package micropolisj.gameplay.evaluation;

import java.util.function.Predicate;
import micropolisj.gameplay.setting.CityRule;

/** What the change of the population since the year before does to the score. */
final class PopulationFactor {
  /** Every loss of the original costs 5 % on top of the share that left. */
  private static final double FLAT_LOSS_BASE = 0.95;

  private PopulationFactor() {}

  /**
   * The factor for the score. The order of the floating point operations is that of the original,
   * because it decides the last digit.
   */
  static double factorOf(int cityPop, int deltaCityPop, Predicate<CityRule> rules) {
    double factor = 1.0;
    if (deltaCityPop != cityPop) {
      if (deltaCityPop > 0) {
        factor = (double) deltaCityPop / cityPop + 1.0;
      } else if (deltaCityPop < 0) {
        double base = rules.test(CityRule.LOSSES_COUNT_BY_SHARE) ? 1.0 : FLAT_LOSS_BASE;
        factor = base + (double) deltaCityPop / (cityPop - deltaCityPop);
      }
    }
    return factor;
  }
}
