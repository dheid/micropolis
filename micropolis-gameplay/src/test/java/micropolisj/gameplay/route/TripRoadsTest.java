package micropolisj.gameplay.route;

import static micropolisj.foundation.map.TileConstants.COMBASE;
import static micropolisj.foundation.map.TileConstants.RAILHPOWERV;
import static micropolisj.foundation.map.TileConstants.RAILVPOWERH;
import static micropolisj.foundation.map.TileConstants.ROADS;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.ZoneType;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class TripRoadsTest {

  private static final int ZONE_X = 30;
  private static final int ZONE_Y = 30;

  private final CityMap map = TownFixture.flatParts(1).getMap();
  private final TripRoads roads = new TripRoads(map);

  @ParameterizedTest
  @ValueSource(ints = {RAILHPOWERV, RAILVPOWERH})
  void railCrossingAPowerLineCountsAsRoadAccess(int crossing) {
    map.setTile(ZONE_X - 1, ZONE_Y - 2, (char) crossing);

    assertThat(roads.startAround(ZONE_X, ZONE_Y)).isNotNegative();
  }

  @Test
  void aRoadIsPassable() {
    map.setTile(ZONE_X, ZONE_Y, ROADS);

    assertThat(roads.isPassable(ZONE_X, ZONE_Y)).isTrue();
  }

  @Test
  void bareGroundIsNotPassable() {
    assertThat(roads.isPassable(ZONE_X, ZONE_Y)).isFalse();
  }

  @Test
  void aTileOutsideTheMapIsNotPassable() {
    assertThat(roads.isPassable(-1, 0)).isFalse();
  }

  @Test
  void noRoadAroundAZoneGivesNoStart() {
    assertThat(roads.startAround(ZONE_X, ZONE_Y)).isNegative();
  }

  @Test
  void theStartIsTheIndexOfTheFirstRoadAroundTheZone() {
    map.setTile(ZONE_X - 1, ZONE_Y - 2, ROADS);

    assertThat(roads.startAround(ZONE_X, ZONE_Y))
        .isEqualTo((ZONE_Y - 2) * map.getWidth() + ZONE_X - 1);
  }

  @Test
  void aDestinationBesideATileIsFound() {
    map.setTile(ZONE_X + 1, ZONE_Y, COMBASE);

    assertThat(roads.isBesideDestination(ZoneType.RESIDENTIAL, ZONE_X, ZONE_Y)).isTrue();
  }

  @Test
  void aDiagonalDestinationIsNotBeside() {
    map.setTile(ZONE_X + 1, ZONE_Y + 1, COMBASE);

    assertThat(roads.isBesideDestination(ZoneType.RESIDENTIAL, ZONE_X, ZONE_Y)).isFalse();
  }

  @Test
  void theGridCostsAStepOnARoad() {
    map.setTile(ZONE_X, ZONE_Y, ROADS);

    assertThat(roads.gridFor(ZoneType.RESIDENTIAL).costOf(ZONE_X, ZONE_Y))
        .isEqualTo(TripRoads.STEP_COST);
  }

  @Test
  void theGridEndsBesideADestinationOfItsZoneType() {
    map.setTile(ZONE_X + 1, ZONE_Y, COMBASE);

    assertThat(roads.gridFor(ZoneType.RESIDENTIAL).isGoal(ZONE_X, ZONE_Y)).isTrue();
  }
}
