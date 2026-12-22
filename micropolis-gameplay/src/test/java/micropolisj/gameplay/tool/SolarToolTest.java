package micropolisj.gameplay.tool;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.City;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The tool of the solar plant exists only with its rule (#1143). */
class SolarToolTest {

  private final City city = TownFixture.flatCity(1);

  private City modern() {
    city.getSettings().setMode(GameMode.MODERN);
    return city;
  }

  private void buildSolar() {
    TownFixture.build(city, MicropolisTool.SOLAR, 10, 10);
  }

  private int tile(int x, int y) {
    return city.getCityMap().getTile(x, y);
  }

  @Test
  void needsTheSolarPowerRuleOfBit54() {
    assertThat(MicropolisTool.SOLAR.getRule().map(CityRule::getBit)).contains(54);
  }

  @Test
  void buildsNineTiles() {
    modern();
    buildSolar();

    assertThat(new int[] {tile(9, 9), tile(10, 10), tile(11, 11)})
        .containsExactly(1028, TileConstants.SOLAR_PLANT, 1036);
  }

  @Test
  void charges4000() {
    modern();
    int funds = city.getBudget().getTotalFunds();
    buildSolar();

    assertThat(city.getBudget().getTotalFunds()).isEqualTo(funds - 4000);
  }

  @Test
  void isRefusedInTheClassicMode() {
    buildSolar();

    assertThat(tile(10, 10)).isEqualTo((int) TileConstants.DIRT);
  }

  @Test
  void isClearedByTheBulldozerAsAWhole() {
    modern();
    buildSolar();
    TownFixture.buildOk(city, MicropolisTool.BULLDOZER, 9, 11);

    assertThat(tile(11, 9)).isBetween((int) TileConstants.TINYEXP, TileConstants.TINYEXP + 8);
  }
}
