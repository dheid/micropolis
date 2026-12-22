package micropolisj.gameplay.census;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.statistics.History;
import org.junit.jupiter.api.Test;

/** The demand for industry of an empty city, which rises by 600 a time, from its lowest value. */
class DemandTurnsQuicklyTest {

  private final Demand demand = new Demand();

  private int industryAfterAnUpdate(boolean rule) {
    demand.restore(0, 0, -1500);
    demand.update(
        new Census(), new History(), 7, 0, asked -> rule && asked == CityRule.DEMAND_TURNS_QUICKLY);
    return demand.getIndValve();
  }

  @Test
  void theRuleTurnsALowDemandQuickly() {
    assertThat(industryAfterAnUpdate(true)).isZero();
  }

  @Test
  void withoutTheRuleTheDemandCreepsBack() {
    assertThat(industryAfterAnUpdate(false)).isEqualTo(-900);
  }
}
