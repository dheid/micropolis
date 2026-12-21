package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Random;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The switches of the rules of the modern mode of a city. */
class CityRuleSettingsTest {

  private static final CityRule RULE = CityRule.DECAYING_POWER_CROSSINGS;

  private static City modernTown() {
    City city = TownFixture.town(5);
    city.getSettings().setMode(GameMode.MODERN);
    return city;
  }

  private static City opened(byte[] file) throws IOException {
    City city = new City(new Random(1));
    city.getStorage().open(new ByteArrayInputStream(file));
    return city;
  }

  @Test
  void choosingTheModernModeSwitchesEveryRuleOn() {
    assertThat(modernTown().getSettings().has(RULE)).isTrue();
  }

  @Test
  void aSingleRuleCanBeSwitchedOff() {
    City city = modernTown();

    city.getSettings().switchRule(RULE, /* on= */ false);

    assertThat(city.getSettings().has(RULE)).isFalse();
  }

  @Test
  void choosingTheClassicModeEmptiesTheRules() {
    City city = modernTown();

    city.getSettings().setMode(GameMode.CLASSIC);

    assertThat(city.getSettings().getOptions().rules()).isEmpty();
  }

  @Test
  void aSavedRuleLoadsAsOn() throws IOException {
    byte[] saved = modernTown().getStorage().toBytes();

    assertThat(opened(saved).getSettings().has(RULE)).isTrue();
  }

  @Test
  void aRuleSwitchedOffStaysOffAfterLoading() throws IOException {
    City city = modernTown();
    city.getSettings().switchRule(RULE, /* on= */ false);

    assertThat(opened(city.getStorage().toBytes()).getSettings().has(RULE)).isFalse();
  }

  @Test
  void aScenarioTakesTheRulesOfItsFile() throws IOException {
    City withoutTheRule = modernTown();
    withoutTheRule.getSettings().switchRule(RULE, /* on= */ false);
    byte[] file = withoutTheRule.getStorage().toBytes();
    City city = modernTown();

    city.getStorage().openScenario(new ByteArrayInputStream(file), Scenario.BOSTON);

    assertThat(city.getSettings().has(RULE)).isFalse();
  }
}
