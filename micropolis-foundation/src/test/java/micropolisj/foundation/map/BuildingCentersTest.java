package micropolisj.foundation.map;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** Each tile of a building leads to its center, which carries what is known about the building. */
class BuildingCentersTest {
  private static final CityLocation CENTER = new CityLocation(5, 5);

  /** The last tile of the 4 by 4 coal power plant, two columns and rows away from its center. */
  private static final char LAST_PLANT_TILE = TileConstants.POWERPLANT + 10;

  private static Optional<CityLocation> centerOf(
      int x, int y, Map<CityLocation, Character> placed) {
    return new BuildingCenters(new PlacedTiles(placed)).centerOf(x, y);
  }

  @Test
  void isTheCenterItself() {
    assertThat(centerOf(5, 5, Map.of(CENTER, TileConstants.POWERPLANT))).contains(CENTER);
  }

  @Test
  void isFoundFromTheLastTileOfTheBuilding() {
    assertThat(
            centerOf(
                7,
                7,
                Map.of(CENTER, TileConstants.POWERPLANT, new CityLocation(7, 7), LAST_PLANT_TILE)))
        .contains(CENTER);
  }

  @Test
  void isMissingForThePartOfABuildingThatLostItsCenter() {
    assertThat(centerOf(7, 7, Map.of(new CityLocation(7, 7), LAST_PLANT_TILE))).isEmpty();
  }

  @Test
  void isMissingWhereItWouldLieOffTheMap() {
    assertThat(centerOf(0, 0, Map.of(new CityLocation(0, 0), LAST_PLANT_TILE))).isEmpty();
  }

  @Test
  void isTheEmptyZoneThatAHouseStandsIn() {
    assertThat(
            centerOf(
                6,
                4,
                Map.of(CENTER, TileConstants.RESCLR, new CityLocation(6, 4), TileConstants.HOUSE)))
        .contains(CENTER);
  }

  @Test
  void isMissingForAHouseWithoutAZone() {
    assertThat(centerOf(6, 4, Map.of(new CityLocation(6, 4), TileConstants.HOUSE))).isEmpty();
  }

  @Test
  void isMissingOnBareLand() {
    assertThat(centerOf(5, 5, Map.of())).isEmpty();
  }
}
