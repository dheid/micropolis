package micropolisj.gameplay.tool;

import static micropolisj.foundation.map.TileConstants.DIRT;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.City;
import micropolisj.gameplay.TestTown;
import org.junit.jupiter.api.Test;

class BulldozerTest {

  @Test
  void bulldozerDestroysBuildingWithExplosions() {
    City city = TestTown.flatCity(1);
    TestTown.buildOk(city, MicropolisTool.RESIDENTIAL, 30, 30);

    TestTown.buildOk(city, MicropolisTool.BULLDOZER, 30, 30);

    // a bulldozed zone leaves small explosions that burn out to rubble/dirt
    assertThat(TestTown.countTiles(city, TileConstants.TINYEXP, TileConstants.TINYEXP + 7))
        .isEqualTo(9);
  }

  @Test
  void bulldozerOnEmptyLandIsNotShortOfMoney() {
    City city = TestTown.flatCity(1);

    ToolResult result = TestTown.build(city, MicropolisTool.BULLDOZER, 30, 30);

    assertThat(result).isNotEqualTo(ToolResult.INSUFFICIENT_FUNDS);
  }

  @Test
  void bulldozerLeavesEmptyLandAlone() {
    City city = TestTown.flatCity(1);

    TestTown.build(city, MicropolisTool.BULLDOZER, 30, 30);

    assertThat(city.getCityMap().getTile(30, 30)).isEqualTo(DIRT);
  }
}
