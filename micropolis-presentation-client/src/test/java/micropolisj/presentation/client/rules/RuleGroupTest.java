package micropolisj.presentation.client.rules;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.stream.Stream;
import micropolisj.gameplay.setting.CityRule;
import org.junit.jupiter.api.Test;

class RuleGroupTest {
  @Test
  void holdsEveryRuleInExactlyOneGroup() {
    assertThat(CityRule.values())
        .allSatisfy(rule ->
            assertThat(
                    Stream.of(RuleGroup.values()).filter(group -> group.getRules().contains(rule)))
                .as(rule.name())
                .hasSize(1));
  }

  @Test
  void findsTheGroupOfARule() {
    assertThat(RuleGroup.containing(CityRule.RADIATION_CLEANUP)).isEqualTo(RuleGroup.DISASTERS);
  }

  @Test
  void listsTheGroupsInTheOrderOfTheDialog() {
    assertThat(RuleGroup.values())
        .containsExactly(
            RuleGroup.GROWTH,
            RuleGroup.TRAFFIC_AND_POWER,
            RuleGroup.CITY_SERVICES,
            RuleGroup.DISASTERS);
  }

  @Test
  void listsTheRulesOfAGroupInTheOrderOfTheDialog() {
    assertThat(RuleGroup.DISASTERS.getRules())
        .containsExactly(
            CityRule.EARTHQUAKE_NOTICE,
            CityRule.DISASTER_RESPITE,
            CityRule.CAREFUL_PILOTS,
            CityRule.PURPOSEFUL_MONSTER,
            CityRule.TORNADO_TRACK,
            CityRule.STEADY_COURSES,
            CityRule.GAUSSIAN_POLLUTION,
            CityRule.GREEN_FILTERS_POLLUTION,
            CityRule.WIND_DRIFTS_POLLUTION,
            CityRule.FIRE_PREVENTION,
            CityRule.FIRE_CONTAINMENT,
            CityRule.WIND_SPREADS_FIRE,
            CityRule.RUINED_ZONES_REGROW,
            CityRule.PROTECTED_REACTORS,
            CityRule.RADIATION_CLEANUP);
  }

  @Test
  void nameTheGroupsInTheBundle() {
    assertThat(Arrays.stream(RuleGroup.values()).map(RuleGroup::getTextKey))
        .containsExactly(
            "rules.group.growth",
            "rules.group.traffic_and_power",
            "rules.group.city_services",
            "rules.group.disasters");
  }
}
