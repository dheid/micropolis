package micropolisj.gameplay;

import static micropolisj.gameplay.RouteTown.FIRST_X;
import static micropolisj.gameplay.RouteTown.LAST_X;
import static micropolisj.gameplay.RouteTown.ROAD_Y;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.foundation.map.CityLocation;
import org.junit.jupiter.api.Test;

/** The route of the trips of a zone along a straight road, as the query tool finds it (#1278). */
class ZoneRouteTest {
  private final RouteTown town = new RouteTown();

  @Test
  void aStraightRoadOfEightTilesIsARouteOfEightPositions() {
    town.straightRoadToAShop();

    assertThat(town.route()).hasSize(8);
  }

  @Test
  void theRouteStartsBesideTheZone() {
    town.straightRoadToAShop();

    assertThat(town.route()).first().isEqualTo(new CityLocation(FIRST_X, ROAD_Y));
  }

  @Test
  void theRouteEndsBesideTheDestination() {
    town.straightRoadToAShop();

    assertThat(town.route()).last().isEqualTo(new CityLocation(LAST_X, ROAD_Y));
  }

  @Test
  void askingForTheRouteAddsNoTripToTheRoadsOfIt() {
    town.straightRoadToAShop();

    List<Integer> densities =
        town.route().stream()
            .map(cell -> town.getParts().getScans().getTrafficDensity(cell.getX(), cell.getY()))
            .toList();

    assertThat(densities).hasSize(8).containsOnly(0);
  }
}
