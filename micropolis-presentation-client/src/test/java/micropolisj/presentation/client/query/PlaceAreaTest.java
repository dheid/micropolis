package micropolisj.presentation.client.query;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** The picture of a queried place shows the whole building, whichever of its tiles was queried. */
class PlaceAreaTest {

  private static PlaceArea around(int x, int y) {
    return PlaceArea.around(new CoalPlantMap(), x, y);
  }

  @Test
  void isTheWholeBuildingAtItsLastTile() {
    int last = CoalPlantMap.EDGE - 1;
    assertThat(around(CoalPlantMap.LEFT + last, CoalPlantMap.TOP + last))
        .isEqualTo(
            new PlaceArea(
                CoalPlantMap.LEFT, CoalPlantMap.TOP, CoalPlantMap.EDGE, CoalPlantMap.EDGE));
  }

  @Test
  void isThePlaceWithItsNeighborsWithoutABuilding() {
    assertThat(around(5, 6)).isEqualTo(new PlaceArea(4, 5, 3, 3));
  }

  @Test
  void staysOnTheMapInItsLastCorner() {
    assertThat(around(39, 29)).isEqualTo(new PlaceArea(37, 27, 3, 3));
  }

  @Test
  void staysOnTheMapInItsFirstCorner() {
    assertThat(around(0, 0)).isEqualTo(new PlaceArea(0, 0, 3, 3));
  }
}
