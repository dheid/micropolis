package micropolisj.gameplay.tool;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.City;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The tool of the wide road exists only with its rule (#1144). */
class WideRoadToolTest {

  private final City city = TownFixture.flatCity(1);

  WideRoadToolTest() {
    city.getSettings().setMode(GameMode.MODERN);
  }

  private int funds() {
    return city.getBudget().getTotalFunds();
  }

  private ToolResult build() {
    return TownFixture.build(city, MicropolisTool.WIDE_ROADS, 10, 10);
  }

  @Test
  void needsTheWideRoadRuleOfBit58() {
    assertThat(MicropolisTool.WIDE_ROADS.getRule().map(CityRule::getBit)).contains(58);
  }

  @Test
  void charges30ATile() {
    int funds = funds();
    build();

    assertThat(funds()).isEqualTo(funds - 30);
  }

  @Test
  void isRefusedWhileTheRuleIsOff() {
    city.getSettings().switchRule(CityRule.WIDE_ROADS, /* on= */ false);
    build();

    assertThat((int) city.getCityMap().getTile(10, 10)).isEqualTo(TileConstants.DIRT);
  }

  @Test
  void isRefusedInTheClassicMode() {
    city.getSettings().setMode(GameMode.CLASSIC);
    int funds = funds();
    build();

    assertThat(funds()).isEqualTo(funds);
  }

  @Test
  void leavesTheRoadToolToRunOverIt() {
    build();

    assertThat(
            MicropolisTool.ROADS
                .beginStroke(city.getToolTarget(), 10, 10)
                .getPreview()
                .getProblem())
        .isEmpty();
  }
}
