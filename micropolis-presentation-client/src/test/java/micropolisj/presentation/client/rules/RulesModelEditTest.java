package micropolisj.presentation.client.rules;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.EnumSet;
import java.util.Set;
import micropolisj.gameplay.setting.CityRule;
import org.junit.jupiter.api.Test;

class RulesModelEditTest {
  private static final Set<CityRule> SOME =
      EnumSet.of(CityRule.CHEAPEST_ROUTES, CityRule.RADIATION_CLEANUP);

  @Test
  void startsWithTheRulesOfTheCity() {
    assertThat(RulesModelFixture.withRules(SOME).view().on())
        .containsExactlyInAnyOrderElementsOf(SOME);
  }

  @Test
  void switchesARuleOn() {
    RulesModel model = RulesModelFixture.withAllRulesOff();

    model.switchRule(CityRule.RAIL_NOISE, /* on= */ true);

    assertThat(model.rules()).containsExactly(CityRule.RAIL_NOISE);
  }

  @Test
  void switchesARuleOff() {
    RulesModel model = RulesModelFixture.withAllRulesOn();

    model.switchRule(CityRule.RAIL_NOISE, /* on= */ false);

    assertThat(model.rules()).doesNotContain(CityRule.RAIL_NOISE);
  }

  @Test
  void leavesTheGivenRulesAlone() {
    Set<CityRule> given = EnumSet.of(CityRule.CHEAPEST_ROUTES);
    RulesModel model = RulesModelFixture.withRules(given);

    model.switchRule(CityRule.RAIL_NOISE, /* on= */ true);

    assertThat(given).containsExactly(CityRule.CHEAPEST_ROUTES);
  }

  @Test
  void isUnchangedBeforeAnEdit() {
    assertThat(RulesModelFixture.withRules(SOME).isChanged()).isFalse();
  }

  @Test
  void isChangedByAnEdit() {
    RulesModel model = RulesModelFixture.withRules(SOME);

    model.switchRule(CityRule.RAIL_NOISE, /* on= */ true);

    assertThat(model.isChanged()).isTrue();
  }

  @Test
  void isUnchangedWhenAnEditIsTakenBack() {
    RulesModel model = RulesModelFixture.withRules(SOME);
    model.switchRule(CityRule.RAIL_NOISE, /* on= */ true);

    model.switchRule(CityRule.RAIL_NOISE, /* on= */ false);

    assertThat(model.isChanged()).isFalse();
  }
}
