package micropolisj.foundation.map;

import static micropolisj.foundation.map.TileConstants.LAST_WIDE_ROAD;
import static micropolisj.foundation.map.TileConstants.WIDE_HROADPOWER;
import static micropolisj.foundation.map.TileConstants.WIDE_ROADS;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

/**
 * The tiles of the wide road are roads, shaped as the normal ones (#1144); those under a power line
 * are in {@link WideRoadPowerCrossingTest}.
 */
class WideRoadTileTest {

  private static IntStream shapes() {
    return IntStream.range(WIDE_ROADS, WIDE_HROADPOWER);
  }

  @Test
  void standInForTheNormalRoadOfTheSameShape() {
    assertThat(shapes().map(TileConstants::standInOf).toArray())
        .containsExactly(IntStream.rangeClosed(66, 76).toArray());
  }

  @Test
  void areRoads() {
    assertThat(shapes()).allMatch(TileConstants::isRoad).allMatch(TileConstants::isRoadDynamic);
  }

  @Test
  void connectToEveryNeighbor() {
    assertThat(shapes())
        .allMatch(TileConstants::roadConnectsNorth)
        .allMatch(TileConstants::roadConnectsEast)
        .allMatch(TileConstants::roadConnectsSouth)
        .allMatch(TileConstants::roadConnectsWest);
  }

  @Test
  void floodAndBurnLikeRoadsAndAreNoBridge() {
    assertThat(shapes())
        .allMatch(TileConstants::isFloodable)
        .allMatch(TileConstants::isCombustible)
        .noneMatch(TileConstants::isBridge);
  }

  @Test
  void areDescribedByTheNumber39() {
    assertThat(shapes().map(TileConstants::getDescriptionNumber)).containsOnly(39);
  }

  @Test
  void doNotReachBeyondTheirShapes() {
    assertThat(IntStream.of(WIDE_ROADS - 1, LAST_WIDE_ROAD + 1))
        .noneMatch(TileConstants::isWideRoad);
  }

  @Test
  void haveTheShapeOfTheirStandIn() {
    assertThat(shapes().map(TileConstants::normalRoadOf).toArray())
        .containsExactly(IntStream.rangeClosed(66, 76).toArray());
  }

  @Test
  void areTheWideFormOfTheNormalShapes() {
    assertThat(IntStream.rangeClosed(66, 76).map(TileConstants::wideRoadOf).toArray())
        .containsExactly(shapes().toArray());
  }

  @Test
  void areAllWideRoads() {
    assertThat(shapes()).allMatch(TileConstants::isWideRoad);
  }
}
