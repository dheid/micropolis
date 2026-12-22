package micropolisj.presentation.client.rules;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.setting.CityRule;
import org.junit.jupiter.api.Test;

class RulesModelGroupsTest {
  private final RulesModel model = RulesModelFixture.withAllRulesOn();

  @Test
  void startsWithTheFirstGroup() {
    assertThat(model.view().chosenGroup()).isEqualTo(RuleGroup.GROWTH);
  }

  @Test
  void startsWithoutASearch() {
    assertThat(model.view().searching()).isFalse();
  }

  @Test
  void showsTheRulesOfTheChosenGroup() {
    model.chooseGroup(RuleGroup.DISASTERS);

    assertThat(model.view().sections())
        .containsExactly(new RuleSection(RuleGroup.DISASTERS, RuleGroup.DISASTERS.getRules()));
  }

  @Test
  void remembersTheChosenGroup() {
    model.chooseGroup(RuleGroup.CITY_SERVICES);

    assertThat(model.view().chosenGroup()).isEqualTo(RuleGroup.CITY_SERVICES);
  }

  @Test
  void countsTheRulesOfTheChosenGroup() {
    model.chooseGroup(RuleGroup.DISASTERS);

    assertThat(model.view().shownCount()).isEqualTo(RuleGroup.DISASTERS.getRules().size());
  }

  @Test
  void showsNoRuleOfAnotherGroup() {
    model.chooseGroup(RuleGroup.DISASTERS);

    assertThat(model.view().sections().getFirst().rules()).doesNotContain(CityRule.CHEAPEST_ROUTES);
  }
}
