package micropolisj.gameplay.evaluation;

import micropolisj.gameplay.setting.CityRule;

/** How much the citizens complain about pollution. */
final class PollutionSeverity {
  private PollutionSeverity() {}

  /**
   * The average of every polluted place as in the original, or with {@link
   * CityRule#POLLUTION_AT_HOMES} the pollution where the citizens live.
   */
  static int severityOf(CityReadings city) {
    if (city.rules().test(CityRule.POLLUTION_AT_HOMES)) {
      return city.averages().getHomePollutionAverage();
    }
    return city.averages().getPollutionAverage();
  }
}
