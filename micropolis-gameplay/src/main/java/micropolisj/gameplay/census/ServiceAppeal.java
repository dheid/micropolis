package micropolisj.gameplay.census;

import java.util.function.Predicate;
import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CensusView;
import micropolisj.gameplay.economy.CityBudget;
import micropolisj.gameplay.setting.CityRule;

/** How much well run police and fire departments make the taxes of a city feel lighter. */
public final class ServiceAppeal {

  private ServiceAppeal() {}

  /**
   * The tax effect the demand reacts to: with the rule on, a police and a fire station and both
   * departments at full strength, one percent less than that of the budget, never below 0.
   */
  public static int feltTaxEffect(CityBudget budget, CensusView census, Predicate<CityRule> rules) {
    boolean relieved =
        rules.test(CityRule.SERVICES_ATTRACT)
            && census.get(CensusCounter.POLICE_STATION) > 0
            && census.get(CensusCounter.FIRE_STATION) > 0
            && budget.hasFullStationStrength();
    return relieved ? Math.max(0, budget.getTaxEffect() - 1) : budget.getTaxEffect();
  }
}
