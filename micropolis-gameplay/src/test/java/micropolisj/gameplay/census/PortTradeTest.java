package micropolisj.gameplay.census;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.setting.CityRule;
import org.junit.jupiter.api.Test;

class PortTradeTest {

  private final Census census = new Census();

  PortTradeTest() {
    census.count(CensusCounter.SEAPORT);
    census.count(CensusCounter.SEAPORT);
    census.count(CensusCounter.AIRPORT);
  }

  @Test
  void countsTheSeaportsAndAirportsOfTheCensusWithTheRuleOn() {
    assertThat(PortTrade.countedIn(census, rule -> rule == CityRule.PORT_TRADE))
        .isEqualTo(new PortTrade(2, 1));
  }

  @Test
  void countsNoPortWithTheRuleOff() {
    assertThat(PortTrade.countedIn(census, rule -> false)).isEqualTo(PortTrade.NONE);
  }
}
