package micropolisj.gameplay.tool;

import static micropolisj.foundation.map.TileConstants.DIRT;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.City;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.api.Test;

class BulldozerTest {

  @Test
  void bulldozerDestroysBuildingWithExplosions() {
    City city = TownFixture.flatCity(1);
    TownFixture.buildOk(city, MicropolisTool.RESIDENTIAL, 30, 30);

    TownFixture.buildOk(city, MicropolisTool.BULLDOZER, 30, 30);

    // a bulldozed zone leaves small explosions that burn out to rubble/dirt
    assertThat(TownFixture.countTiles(city, TileConstants.TINYEXP, TileConstants.TINYEXP + 7))
        .isEqualTo(9);
  }

  @Test
  void bulldozerOnEmptyLandIsNotShortOfMoney() {
    City city = TownFixture.flatCity(1);

    ToolResult result = TownFixture.build(city, MicropolisTool.BULLDOZER, 30, 30);

    assertThat(result).isNotEqualTo(ToolResult.INSUFFICIENT_FUNDS);
  }

  @Test
  void bulldozerLeavesEmptyLandAlone() {
    City city = TownFixture.flatCity(1);

    TownFixture.build(city, MicropolisTool.BULLDOZER, 30, 30);

    assertThat(city.getCityMap().getTile(30, 30)).isEqualTo(DIRT);
  }

  @Test
  void bulldozingTheFieldDuringAGameDestroysTheStadium() {
    City city = TownFixture.flatCity(1);
    TownFixture.buildOk(city, MicropolisTool.STADIUM, 30, 30);
    city.getCityMap().setTile(30, 30, TileConstants.FULLSTADIUM);
    city.getCityMap().setTile(31, 30, TileConstants.FOOTBALLGAME1);

    TownFixture.buildOk(city, MicropolisTool.BULLDOZER, 31, 30);

    assertThat(TileConstants.isZoneCenter(city.getCityMap().getTile(30, 30))).isFalse();
  }
}
