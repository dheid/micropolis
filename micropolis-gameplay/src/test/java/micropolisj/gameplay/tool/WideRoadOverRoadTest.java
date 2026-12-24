package micropolisj.gameplay.tool;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.City;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The wide road tool replaces a normal road at once, without the bulldozer. */
class WideRoadOverRoadTest {
  private static final int X = 10;
  private static final int Y = 10;

  private final City city = TownFixture.flatCity(1);

  WideRoadOverRoadTest() {
    city.getSettings().setMode(GameMode.MODERN);
    // on in a new city
    city.getSettings().toggleAutoBulldoze();
  }

  private int tileAfterWideningA(int tile) {
    city.getCityMap().setTile(X, Y, (char) tile);
    TownFixture.build(city, MicropolisTool.WIDE_ROADS, X, Y);
    return city.getCityMap().getTile(X, Y);
  }

  @Test
  void widensARoadWithAClick() {
    assertThat(tileAfterWideningA(TileConstants.ROADS)).isEqualTo(TileConstants.WIDE_ROADS);
  }

  @Test
  void widensARoadWithTraffic() {
    assertThat(tileAfterWideningA(TileConstants.HTRFBASE + 2)).isEqualTo(TileConstants.WIDE_ROADS);
  }

  @Test
  void keepsThePowerLineOverTheRoad() {
    assertThat(tileAfterWideningA(TileConstants.HROADPOWER))
        .isEqualTo(TileConstants.WIDE_HROADPOWER);
  }

  @Test
  void leavesABridgeAsItIs() {
    assertThat(tileAfterWideningA(TileConstants.HBRIDGE)).isEqualTo(TileConstants.HBRIDGE);
  }

  @Test
  void leavesACrossingWithARailAsItIs() {
    assertThat(tileAfterWideningA(TileConstants.HRAILROAD)).isEqualTo(TileConstants.HRAILROAD);
  }

  @Test
  void costsWhatAWideRoadOnFreeLandCosts() {
    city.getCityMap().setTile(X, Y, TileConstants.ROADS);
    int before = city.getBudget().getTotalFunds();
    TownFixture.build(city, MicropolisTool.WIDE_ROADS, X, Y);

    assertThat(before - city.getBudget().getTotalFunds()).isEqualTo(30);
  }
}
