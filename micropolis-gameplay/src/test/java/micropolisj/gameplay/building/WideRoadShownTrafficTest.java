package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.WIDE_HEAVY_TRAFFIC;
import static micropolisj.foundation.map.TileConstants.WIDE_HROADPOWER;
import static micropolisj.foundation.map.TileConstants.WIDE_LIGHT_TRAFFIC;
import static micropolisj.foundation.map.TileConstants.WIDE_ROADS;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.foundation.map.ZoneType;
import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.modernbuilding.ModernBuildings;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** A wide road shows its traffic on its tiles as a normal road does. */
class WideRoadShownTrafficTest {
  private static final int ZONE = 30;
  private static final int ROAD_Y = 26;

  /** A trip adds 12 to the density, and light traffic shows from 64 on, heavy from 192 on. */
  private static final int LIGHT_TRIPS = 6;

  private static final int HEAVY_TRIPS = 16;

  private final CityParts parts = TownFixture.flatParts(1);

  WideRoadShownTrafficTest() {
    parts.getSettings().setMode(GameMode.MODERN);
    for (int y = 21; y <= 28; y++) {
      parts.getMap().setTile(ZONE, y, WIDE_ROADS);
    }
    parts.getMap().setTile(ZONE, 20, TileConstants.COMBASE);
  }

  private void drive(int trips) {
    TrafficGen traffic = new TrafficGen(parts);
    for (int trip = 0; trip < trips; trip++) {
      traffic.makeTraffic(ZoneType.RESIDENTIAL, ZONE, ZONE);
    }
  }

  private int tileAfterScan() {
    parts.getCensus().clear();
    new MapScan(parts, ModernBuildings.behaviors(parts)).scan(0, parts.getMap().getWidth());
    return parts.getMap().getTile(ZONE, ROAD_Y);
  }

  @Test
  void showsLightTraffic() {
    drive(LIGHT_TRIPS);

    assertThat(tileAfterScan()).isEqualTo(WIDE_LIGHT_TRAFFIC);
  }

  @Test
  void showsHeavyTraffic() {
    drive(HEAVY_TRIPS);

    assertThat(tileAfterScan()).isEqualTo(WIDE_HEAVY_TRAFFIC);
  }

  @Test
  void showsNoCarAnyMoreWhenTheTrafficIsGone() {
    parts.getMap().setTile(ZONE, ROAD_Y, WIDE_HEAVY_TRAFFIC);

    assertThat(tileAfterScan()).isEqualTo(WIDE_ROADS);
  }

  @Test
  void keepsItsShape() {
    parts.getMap().setTile(ZONE, ROAD_Y, WIDE_HROADPOWER);
    drive(LIGHT_TRIPS);

    assertThat(tileAfterScan()).isEqualTo(WIDE_LIGHT_TRAFFIC + WIDE_HROADPOWER - WIDE_ROADS);
  }

  @Test
  void costsTheFundNoMoreWithTraffic() {
    drive(HEAVY_TRIPS);
    tileAfterScan();
    tileAfterScan();

    assertThat(parts.getCensus().get(CensusCounter.ROAD)).isEqualTo(16);
  }

  @Test
  void isCrossedByAPowerLineWhileCarsShow() {
    parts.getMap().setTile(ZONE, ROAD_Y, WIDE_HEAVY_TRAFFIC);
    TownFixture.build(new City(parts), MicropolisTool.WIRE, ZONE, ROAD_Y);

    assertThat(TileConstants.isConductive(parts.getMap().getTile(ZONE, ROAD_Y))).isTrue();
  }
}
