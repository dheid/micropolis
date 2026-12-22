package micropolisj.gameplay.census;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.setting.CityRule;
import org.junit.jupiter.api.Test;

/** The trade of two seaports, of which one is at the water. */
class SeaTradeNeedsWaterTest {

  private final Census census = new Census();

  SeaTradeNeedsWaterTest() {
    census.count(CensusCounter.SEAPORT);
    census.count(CensusCounter.SEAPORT);
    census.count(CensusCounter.COASTAL_SEAPORT);
  }

  private int tradingSeaports(Set<CityRule> rules) {
    return PortTrade.countedIn(census, rules::contains).seaports();
  }

  @Test
  void countsOnlyTheSeaportAtTheWater() {
    assertThat(tradingSeaports(Set.of(CityRule.PORT_TRADE, CityRule.SEA_TRADE_NEEDS_WATER)))
        .isEqualTo(1);
  }

  @Test
  void countsEverySeaportWithTheRuleOff() {
    assertThat(tradingSeaports(Set.of(CityRule.PORT_TRADE))).isEqualTo(2);
  }

  @Test
  void countsNoSeaportWithoutPortTrade() {
    assertThat(tradingSeaports(Set.of(CityRule.SEA_TRADE_NEEDS_WATER))).isZero();
  }
}
