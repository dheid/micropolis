package micropolisj.gameplay.setting;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import org.junit.jupiter.api.Test;

class CityRuleEffectTest {

  @Test
  void onlyTheseRulesLeaveTheSimulationAlone() {
    // A rule joins this list only if nothing that happens in the city or that the player can do
    // depends on it, because switching it is then no aid of a run.
    assertThat(Arrays.stream(CityRule.values()).filter(rule -> !rule.changesSimulation()))
        .containsExactlyInAnyOrder(
            CityRule.EXACT_QUERY_NAMES, CityRule.EARTHQUAKE_NOTICE, CityRule.RAILS_COUNT_AS_ROADS);
  }
}
