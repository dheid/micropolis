package micropolisj.gameplay.tool;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.City;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The tool of the city hall exists only with its rule (#397). */
class CityHallToolTest {

  private final City city = TownFixture.flatCity(1);

  private void modern() {
    city.getSettings().setMode(GameMode.MODERN);
  }

  private void buildHall() {
    TownFixture.build(city, MicropolisTool.CITY_HALL, 10, 10);
  }

  private int tile(int x, int y) {
    return city.getCityMap().getTile(x, y);
  }

  @Test
  void needsTheCityHallRuleOfBit56() {
    assertThat(MicropolisTool.CITY_HALL.getRule().map(CityRule::getBit)).contains(56);
  }

  @Test
  void buildsNineTiles() {
    modern();
    buildHall();

    assertThat(new int[] {tile(9, 9), tile(10, 10), tile(11, 11)})
        .containsExactly(1100, TileConstants.CITY_HALL, 1108);
  }

  @Test
  void charges5000() {
    modern();
    int funds = city.getBudget().getTotalFunds();
    buildHall();

    assertThat(city.getBudget().getTotalFunds()).isEqualTo(funds - 5000);
  }

  @Test
  void chargesNothingWhileTheRuleIsOff() {
    modern();
    city.getSettings().switchRule(CityRule.CITY_HALLS, /* on= */ false);
    int funds = city.getBudget().getTotalFunds();
    buildHall();

    assertThat(city.getBudget().getTotalFunds()).isEqualTo(funds);
  }

  @Test
  void isRefusedInTheClassicMode() {
    buildHall();

    assertThat(tile(10, 10)).isEqualTo((int) TileConstants.DIRT);
  }

  @Test
  void isClearedByTheBulldozerAsAWhole() {
    modern();
    buildHall();
    TownFixture.buildOk(city, MicropolisTool.BULLDOZER, 9, 11);

    assertThat(tile(11, 9)).isBetween((int) TileConstants.TINYEXP, TileConstants.TINYEXP + 8);
  }
}
