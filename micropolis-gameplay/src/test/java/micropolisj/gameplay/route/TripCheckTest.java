package micropolisj.gameplay.route;

import static micropolisj.foundation.map.TileConstants.COMBASE;
import static micropolisj.foundation.map.TileConstants.LHTHR;
import static micropolisj.foundation.map.TileConstants.ROADS;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.ZoneType;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.api.Test;

/** How the trips of a zone fare on a plain map. */
class TripCheckTest {
  private static final int CENTER_X = 30;
  private static final int CENTER_Y = 30;

  /** The row of road below the zone, which touches it at its lower left corner. */
  private static final int ROAD_Y = CENTER_Y + 2;

  private final CityParts parts = TownFixture.flatParts(1);
  private final CityMap map = parts.getMap();
  private final TripCheck check = new TripCheck(map, parts.getSettings());

  private void road(int fromX, int toX) {
    for (int x = fromX; x <= toX; x++) {
      map.setTile(x, ROAD_Y, ROADS);
    }
  }

  @Test
  void findsNoRoadAroundABareZone() {
    assertThat(check.outcomeFor(ZoneType.COMMERCIAL, CENTER_X, CENTER_Y))
        .isEqualTo(TripOutcome.NO_ROAD);
  }

  @Test
  void findsNoDestinationAtTheEndOfARoad() {
    road(CENTER_X - 1, CENTER_X + 3);

    assertThat(check.outcomeFor(ZoneType.INDUSTRIAL, CENTER_X, CENTER_Y))
        .isEqualTo(TripOutcome.NO_DESTINATION);
  }

  @Test
  void arrivesAtTheDestinationOfAShop() {
    road(CENTER_X - 1, CENTER_X + 6);
    map.setTile(CENTER_X + 7, ROAD_Y, LHTHR);

    assertThat(check.outcomeFor(ZoneType.COMMERCIAL, CENTER_X, CENTER_Y))
        .isEqualTo(TripOutcome.ARRIVED);
  }

  @Test
  void findsNoDestinationBeyondTheMaximumOfSteps() {
    road(CENTER_X - 1, CENTER_X + TripRoads.MAX_ROUTE_STEPS + 6);
    map.setTile(CENTER_X + TripRoads.MAX_ROUTE_STEPS + 7, ROAD_Y, COMBASE);

    assertThat(check.outcomeFor(ZoneType.RESIDENTIAL, CENTER_X, CENTER_Y))
        .isEqualTo(TripOutcome.NO_DESTINATION);
  }
}
