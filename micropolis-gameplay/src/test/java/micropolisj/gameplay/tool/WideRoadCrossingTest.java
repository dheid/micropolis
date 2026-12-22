package micropolisj.gameplay.tool;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.City;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The tool of the wide road crosses neither water, power lines nor rails (#1144). */
class WideRoadCrossingTest {

  private final City city = TownFixture.flatCity(1);
  private final int funds = city.getBudget().getTotalFunds();

  WideRoadCrossingTest() {
    city.getSettings().setMode(GameMode.MODERN);
  }

  private int[] tileAndFundsAfterBuildingOn(int tile) {
    city.getCityMap().setTile(10, 10, (char) tile);
    TownFixture.build(city, MicropolisTool.WIDE_ROADS, 10, 10);
    return new int[] {city.getCityMap().getTile(10, 10), city.getBudget().getTotalFunds()};
  }

  @Test
  void leavesWaterAsItIsAndChargesNothing() {
    assertThat(tileAndFundsAfterBuildingOn(TileConstants.RIVER))
        .containsExactly(TileConstants.RIVER, funds);
  }

  @Test
  void refusesAPowerLine() {
    assertThat(tileAndFundsAfterBuildingOn(TileConstants.LHPOWER))
        .containsExactly(TileConstants.LHPOWER, funds);
  }

  @Test
  void refusesARail() {
    assertThat(tileAndFundsAfterBuildingOn(TileConstants.LHRAIL))
        .containsExactly(TileConstants.LHRAIL, funds);
  }
}
