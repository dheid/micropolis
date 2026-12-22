package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.COMBASE;
import static micropolisj.foundation.map.TileConstants.ROADS;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import micropolisj.foundation.map.ZoneType;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** The trips of a zone beside a stub, with {@link CityRule#TRIPS_USE_ALL_ROADS}. */
class AllRoadsTrafficTest {

  private static final int ZONE_X = 30;
  private static final int ZONE_Y = 30;

  /** The row of road below the zone, on the other side of the stub north of it. */
  private static final int ROAD_Y = ZONE_Y + 2;

  private final CityParts parts = TownFixture.flatParts(1);

  AllRoadsTrafficTest() {
    parts.getSettings().setMode(GameMode.MODERN);
  }

  /** The stub is the tile that the perimeter of the zone finds first. */
  private void buildStub() {
    parts.getMap().setTile(ZONE_X - 1, ZONE_Y - 2, ROADS);
  }

  private void buildRoadToShop() {
    for (int x = ZONE_X; x <= ZONE_X + 6; x++) {
      parts.getMap().setTile(x, ROAD_Y, ROADS);
    }
    parts.getMap().setTile(ZONE_X + 7, ROAD_Y, COMBASE);
  }

  private int makeTraffic() {
    return new TrafficGen(parts).makeTraffic(ZoneType.RESIDENTIAL, ZONE_X, ZONE_Y);
  }

  /** The upper left tiles of the overlay cells with traffic, as {@code x,y}, row by row. */
  private List<String> loadedTiles() {
    List<String> loaded = new ArrayList<>();
    for (int y = 0; y < parts.getMap().getHeight(); y += 2) {
      for (int x = 0; x < parts.getMap().getWidth(); x += 2) {
        if (parts.getScans().getTrafficDensity(x, y) > 0) {
          loaded.add(x + "," + y);
        }
      }
    }
    return loaded;
  }

  @Test
  void aTripArrivesFromTheOtherSideOfAStub() {
    buildStub();
    buildRoadToShop();

    assertThat(makeTraffic()).isEqualTo(1);
  }

  @Test
  void theTrafficIsCountedOnTheRoadThatLeadsThere() {
    buildStub();
    buildRoadToShop();

    makeTraffic();

    assertThat(loadedTiles()).containsExactly("32,32", "34,32");
  }

  @Test
  void twoStubsLeadNowhere() {
    buildStub();
    parts.getMap().setTile(ZONE_X, ROAD_Y, ROADS);

    assertThat(makeTraffic()).isZero();
  }

  @Test
  void aZoneWithoutARoadFindsNone() {
    assertThat(makeTraffic()).isEqualTo(-1);
  }

  @ParameterizedTest
  @EnumSource(
      value = CityRule.class,
      names = {"TRIPS_USE_ALL_ROADS", "CHEAPEST_ROUTES"})
  void withoutEitherRuleTheStubHidesTheRoad(CityRule rule) {
    parts.getSettings().switchRule(rule, /* on= */ false);
    buildStub();
    buildRoadToShop();

    assertThat(makeTraffic()).isZero();
  }
}
