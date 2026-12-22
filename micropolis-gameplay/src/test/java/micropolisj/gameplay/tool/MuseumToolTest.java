package micropolisj.gameplay.tool;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.City;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The tool of the museum exists only with its rule (#396). */
class MuseumToolTest {

  private final City city = TownFixture.flatCity(1);

  private void modern() {
    city.getSettings().setMode(GameMode.MODERN);
  }

  private void buildMuseum() {
    TownFixture.build(city, MicropolisTool.MUSEUM, 10, 10);
  }

  private int tile(int x, int y) {
    return city.getCityMap().getTile(x, y);
  }

  @Test
  void needsTheCultureRuleOfBit55() {
    assertThat(MicropolisTool.MUSEUM.getRule().map(CityRule::getBit)).contains(55);
  }

  @Test
  void buildsNineTiles() {
    modern();
    buildMuseum();

    assertThat(new int[] {tile(9, 9), tile(10, 10), tile(11, 11)})
        .containsExactly(1070, TileConstants.MUSEUM, 1078);
  }

  @Test
  void charges2000() {
    modern();
    int funds = city.getBudget().getTotalFunds();
    buildMuseum();

    assertThat(city.getBudget().getTotalFunds()).isEqualTo(funds - 2000);
  }

  @Test
  void isRefusedInTheClassicMode() {
    buildMuseum();

    assertThat(tile(10, 10)).isEqualTo((int) TileConstants.DIRT);
  }

  @Test
  void isClearedByTheBulldozerAsAWhole() {
    modern();
    buildMuseum();
    TownFixture.buildOk(city, MicropolisTool.BULLDOZER, 9, 11);

    assertThat(tile(11, 9)).isBetween((int) TileConstants.TINYEXP, TileConstants.TINYEXP + 8);
  }
}
