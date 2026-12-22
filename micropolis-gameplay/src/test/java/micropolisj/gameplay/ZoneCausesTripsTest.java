package micropolisj.gameplay;

import static micropolisj.foundation.map.TileConstants.COMBASE;
import static micropolisj.foundation.map.TileConstants.ROADS;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.view.ZoneCause;
import org.junit.jupiter.api.Test;

/**
 * The causes of a zone whose trips fail, in a modern city with {@link CityRule#CHEAPEST_ROUTES}.
 */
class ZoneCausesTripsTest {
  private static final int X = 30;
  private static final int Y = 30;

  /** The row of road below the zone, which touches the zone at its lower left corner. */
  private static final int ROAD_Y = Y + 2;

  /** Enough trips to fill a cell of the traffic map. */
  private static final int TRIPS_TO_JAM = 5;

  private static final List<ZoneCause> TRIP_CAUSES =
      List.of(ZoneCause.NO_ROAD, ZoneCause.NO_ROAD_OR_STATION, ZoneCause.NO_DESTINATION_IN_REACH);

  private final CityParts parts = TownFixture.flatParts(1);
  private final City city = new City(parts);

  ZoneCausesTripsTest() {
    parts.getSettings().setMode(GameMode.MODERN);
    TownFixture.buildOk(city, MicropolisTool.RESIDENTIAL, X, Y);
  }

  private List<ZoneCause> causes() {
    return city.getZoneQuery().statusAt(X, Y).getCauses();
  }

  private void road(int fromX, int toX) {
    for (int x = fromX; x <= toX; x++) {
      parts.getMap().setTile(x, ROAD_Y, ROADS);
    }
  }

  @Test
  void namesMissingRoadAndStationFirstForAZoneWithoutEither() {
    assertThat(causes()).first().isEqualTo(ZoneCause.NO_ROAD_OR_STATION);
  }

  @Test
  void namesMissingRoadFromAnyTileOfTheZone() {
    assertThat(city.getZoneQuery().statusAt(X + 1, Y + 1).getCauses())
        .first()
        .isEqualTo(ZoneCause.NO_ROAD_OR_STATION);
  }

  @Test
  void namesMissingDestinationForADeadEndRoad() {
    road(X - 1, X + 3);

    assertThat(causes()).first().isEqualTo(ZoneCause.NO_DESTINATION_IN_REACH);
  }

  @Test
  void namesNeitherForARoadToAShop() {
    road(X - 1, X + 6);
    parts.getMap().setTile(X + 7, ROAD_Y, COMBASE);

    assertThat(causes()).doesNotContainAnyElementsOf(TRIP_CAUSES);
  }

  @Test
  void namesNeitherWhenAJamBlocksTheOnlyRoad() {
    road(X - 1, X + 6);
    parts.getMap().setTile(X + 7, ROAD_Y, COMBASE);
    for (int x = X - 1; x <= X + 6; x++) {
      for (int trip = 0; trip < TRIPS_TO_JAM; trip++) {
        parts.getScans().getTraffic().addTrip(x, ROAD_Y, parts.getRandom());
      }
    }

    assertThat(causes()).doesNotContainAnyElementsOf(TRIP_CAUSES);
  }

  @Test
  void namesNeitherWithoutTheRules() {
    parts.getSettings().switchRule(CityRule.CHEAPEST_ROUTES, /* on= */ false);
    parts.getSettings().switchRule(CityRule.ZONES_NEED_ROADS, /* on= */ false);

    assertThat(causes()).doesNotContainAnyElementsOf(TRIP_CAUSES);
  }

  @Test
  void namesNeitherInTheClassicMode() {
    parts.getSettings().setMode(GameMode.CLASSIC);

    assertThat(causes()).doesNotContainAnyElementsOf(TRIP_CAUSES);
  }

  @Test
  void changesNoTrafficDensityByAsking() {
    road(X - 1, X + 3);
    int before = parts.getScans().getTrafficDensity(X, ROAD_Y);

    causes();

    assertThat(parts.getScans().getTrafficDensity(X, ROAD_Y)).isEqualTo(before);
  }
}
