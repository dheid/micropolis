package micropolisj.presentation.client.rules;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.setting.CityRule;
import org.junit.jupiter.api.Test;

class RulesModelBulkTest {
  @Test
  void switchesOffTheRulesOfTheChosenGroupOnly() {
    RulesModel model = RulesModelFixture.withAllRulesOn();
    model.chooseGroup(RuleGroup.DISASTERS);

    model.turnShownOff();

    assertThat(model.rules())
        .doesNotContainAnyElementsOf(RuleGroup.DISASTERS.getRules())
        .contains(CityRule.CHEAPEST_ROUTES);
  }

  @Test
  void switchesOnTheRulesOfTheChosenGroupOnly() {
    RulesModel model = RulesModelFixture.withAllRulesOff();
    model.chooseGroup(RuleGroup.DISASTERS);

    model.turnShownOn();

    assertThat(model.rules()).containsExactlyInAnyOrderElementsOf(RuleGroup.DISASTERS.getRules());
  }

  @Test
  void switchesOffTheSearchHitsOnly() {
    RulesModel model = RulesModelFixture.withAllRulesOn();
    model.setQuery("woods");

    model.turnShownOff();

    assertThat(model.rules()).hasSize(CityRule.values().length - 1);
  }

  @Test
  void switchesOnTheSearchHitsOnly() {
    RulesModel model = RulesModelFixture.withAllRulesOff();
    model.setQuery("woods");

    model.turnShownOn();

    assertThat(model.rules()).containsExactly(CityRule.VALUED_PUBLIC_BUILDINGS);
  }

  @Test
  void switchesAllRulesOffWhateverIsShown() {
    RulesModel model = RulesModelFixture.withAllRulesOn();
    model.chooseGroup(RuleGroup.DISASTERS);

    model.turnAllOff();

    assertThat(model.rules()).isEmpty();
  }

  @Test
  void switchesAllRulesOnWhileSearching() {
    RulesModel model = RulesModelFixture.withAllRulesOff();
    model.setQuery("woods");

    model.turnAllOn();

    assertThat(model.rules()).containsExactlyInAnyOrder(CityRule.values());
  }
}
