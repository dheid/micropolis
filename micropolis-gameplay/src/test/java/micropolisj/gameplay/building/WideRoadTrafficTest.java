package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.WIDE_ROADS;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.ZoneType;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.modernbuilding.ModernBuildings;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** Trips pass from a normal road over a wide one (#1144). */
class WideRoadTrafficTest {

  private final CityParts parts = TownFixture.flatParts(1);
  private final City city = new City(parts);

  WideRoadTrafficTest() {
    parts.getSettings().setMode(GameMode.MODERN);
    TownFixture.buildOk(city, MicropolisTool.RESIDENTIAL, 10, 10);
    TownFixture.buildOk(city, MicropolisTool.COMMERCIAL, 22, 10);
    road(MicropolisTool.ROADS, 9, 14);
    road(MicropolisTool.WIDE_ROADS, 15, 17);
    road(MicropolisTool.ROADS, 18, 23);
  }

  private void road(MicropolisTool tool, int fromX, int toX) {
    for (int x = fromX; x <= toX; x++) {
      TownFixture.build(city, tool, x, 12);
    }
  }

  @Test
  void findADestinationBehindAWideRoad() {
    assertThat(new TrafficGen(parts).makeTraffic(ZoneType.RESIDENTIAL, 10, 10)).isEqualTo(1);
  }

  @Test
  void keepTheirTileWhenTheMapIsScanned() {
    new MapScan(parts, ModernBuildings.behaviors(parts)).scan(0, parts.getMap().getWidth());

    assertThat((int) city.getCityMap().getTile(16, 12)).isEqualTo((int) WIDE_ROADS);
  }
}
