package micropolisj.gameplay.census;

import java.util.function.Predicate;
import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CensusView;
import micropolisj.gameplay.setting.CityRule;

/**
 * The ports that bring customers from outside the city: the seaports that count for industry, with
 * {@link CityRule#SEA_TRADE_NEEDS_WATER} only those at the water, and the airports that count for
 * commerce (rule {@link CityRule#PORT_TRADE}).
 */
public record PortTrade(int seaports, int airports) {

  /** The trade of a city without the rule, or without ports. */
  public static final PortTrade NONE = new PortTrade(0, 0);

  /** The ports of the census, or none while the rule is off. */
  public static PortTrade countedIn(CensusView census, Predicate<CityRule> rules) {
    if (!rules.test(CityRule.PORT_TRADE)) {
      return NONE;
    }
    CensusCounter seaports =
        rules.test(CityRule.SEA_TRADE_NEEDS_WATER)
            ? CensusCounter.COASTAL_SEAPORT
            : CensusCounter.SEAPORT;
    return new PortTrade(census.get(seaports), census.get(CensusCounter.AIRPORT));
  }
}
