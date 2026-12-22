package micropolisj.gameplay.route;

import static micropolisj.foundation.map.TileConstants.HOSPITAL;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** Which zones are listed as touched by no road or rail. */
class RoadlessZonesTest {
  private static final int X = 30;
  private static final int Y = 30;

  private final CityParts parts = TownFixture.flatParts(1);
  private final CityMap map = parts.getMap();
  private final City city = new City(parts);
  private final RoadlessZones zones = new RoadlessZones(map, parts.getSettings());

  private void build(MicropolisTool tool, int x, int y) {
    TownFixture.buildOk(city, tool, x, y);
    map.setTilePower(x, y, /* power= */ true);
  }

  @ParameterizedTest
  @EnumSource(
      value = MicropolisTool.class,
      names = {"RESIDENTIAL", "COMMERCIAL", "INDUSTRIAL"})
  void listsAPoweredZoneWithoutRoadByItsCenter(MicropolisTool zone) {
    build(zone, X, Y);

    assertThat(zones.find()).containsExactly(new CityLocation(X, Y));
  }

  @ParameterizedTest
  @EnumSource(
      value = MicropolisTool.class,
      names = {"ROADS", "RAIL"})
  void dropsAZoneOnceARoadOrRailLiesBeside(MicropolisTool way) {
    build(MicropolisTool.RESIDENTIAL, X, Y);

    TownFixture.buildOk(city, way, X, Y + 2);

    assertThat(zones.find()).isEmpty();
  }

  @Test
  void listsZonesRowByRow() {
    build(MicropolisTool.COMMERCIAL, X, Y + 10);
    build(MicropolisTool.INDUSTRIAL, X + 10, Y);
    build(MicropolisTool.RESIDENTIAL, X, Y);

    assertThat(zones.find())
        .containsExactly(
            new CityLocation(X, Y), new CityLocation(X + 10, Y), new CityLocation(X, Y + 10));
  }

  @Test
  void leavesOutAZoneWithoutPower() {
    TownFixture.buildOk(city, MicropolisTool.RESIDENTIAL, X, Y);

    assertThat(zones.find()).isEmpty();
  }

  @ParameterizedTest
  @EnumSource(
      value = MicropolisTool.class,
      names = {"POLICE", "POWERPLANT"})
  void leavesOutOtherBuildings(MicropolisTool building) {
    build(building, X, Y);

    assertThat(zones.find()).isEmpty();
  }

  @Test
  void leavesOutAHospital() {
    map.setTile(X, Y, HOSPITAL);
    map.setTilePower(X, Y, /* power= */ true);

    assertThat(zones.find()).isEmpty();
  }

  @Test
  void keepsTheListUnmodifiable() {
    build(MicropolisTool.RESIDENTIAL, X, Y);

    assertThat(zones.find()).isUnmodifiable();
  }
}
