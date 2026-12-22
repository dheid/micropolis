package micropolisj.gameplay.tool;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.City;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The tool of the wind plant exists only with its rule (#398). */
class WindToolTest {

  private final City city = TownFixture.flatCity(1);

  private City modern() {
    city.getSettings().setMode(GameMode.MODERN);
    return city;
  }

  private ToolResult buildWind() {
    return TownFixture.build(city, MicropolisTool.WIND, 10, 10);
  }

  private char tile() {
    return city.getCityMap().getTile(10, 10);
  }

  @Test
  void needsTheWindPowerRule() {
    assertThat(MicropolisTool.WIND.getRule()).contains(CityRule.WIND_POWER);
  }

  @Test
  void buildsAWindPlantInTheModernMode() {
    modern();
    buildWind();

    assertThat(tile()).isEqualTo(TileConstants.WIND_PLANT);
  }

  @Test
  void charges500ForAWindPlant() {
    modern();
    int funds = city.getBudget().getTotalFunds();
    buildWind();

    assertThat(city.getBudget().getTotalFunds()).isEqualTo(funds - 500);
  }

  @Test
  void isRefusedInTheClassicMode() {
    buildWind();

    assertThat(tile()).isEqualTo(TileConstants.DIRT);
  }

  @Test
  void isRefusedWithTheRuleOffWithoutCharge() {
    modern().getSettings().switchRule(CityRule.WIND_POWER, /* on= */ false);
    int funds = city.getBudget().getTotalFunds();
    buildWind();

    assertThat(city.getBudget().getTotalFunds()).isEqualTo(funds);
  }

  @Test
  void previewsNothingButThatTheRuleIsOff() {
    ToolPreview preview =
        MicropolisTool.WIND.beginStroke(city.getToolTarget(), 10, 10).getPreview();

    assertThat(preview.getProblem()).contains(PlacementProblem.RULE_OFF);
  }
}
