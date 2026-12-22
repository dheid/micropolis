package micropolisj.foundation.map;

import static micropolisj.foundation.map.TileConstants.DIRT;
import static micropolisj.foundation.map.TileConstants.HBRIDGE;
import static micropolisj.foundation.map.TileConstants.HPOWER;
import static micropolisj.foundation.map.TileConstants.HRAIL;
import static micropolisj.foundation.map.TileConstants.HRAILROAD;
import static micropolisj.foundation.map.TileConstants.LHPOWER;
import static micropolisj.foundation.map.TileConstants.LHRAIL;
import static micropolisj.foundation.map.TileConstants.LTRFBASE;
import static micropolisj.foundation.map.TileConstants.RAILHPOWERV;
import static micropolisj.foundation.map.TileConstants.RESCLR;
import static micropolisj.foundation.map.TileConstants.ROADS;
import static micropolisj.foundation.map.TileConstants.VBRIDGE;
import static micropolisj.foundation.map.TileConstants.VPOWER;
import static micropolisj.foundation.map.TileConstants.VRAIL;
import static micropolisj.foundation.map.TileConstants.VRAILROAD;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.function.IntPredicate;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Roads, rails and power lines: which tiles are which, and which neighbors they reach, as the tools
 * ask when they lay one.
 */
class TransportTilesTest {

  /** North, east, south and west, as the bit mask of {@code connectedRoad} counts them. */
  private static final int ALL_NEIGHBORS = 15;

  private static Stream<Arguments> connections() {
    return Stream.of(
        connects("bridge", TileConstants::isBridge, HBRIDGE),
        doesNotConnect("bridge", TileConstants::isBridge, ROADS),
        connects("road", TileConstants::isRoad, ROADS),
        doesNotConnect("road", TileConstants::isRoad, HRAILROAD),
        connects("any road", TileConstants::isRoadAny, ROADS),
        connects("any road", TileConstants::isRoadAny, HRAILROAD),
        doesNotConnect("any road", TileConstants::isRoadAny, HPOWER),
        connects("dynamic road", TileConstants::isRoadDynamic, ROADS),
        connects("dynamic road", TileConstants::isRoadDynamic, LTRFBASE + 2),
        doesNotConnect("dynamic road", TileConstants::isRoadDynamic, HBRIDGE),
        connects("rail", TileConstants::isRail, HRAIL),
        doesNotConnect("rail", TileConstants::isRail, RESCLR),
        connects("any rail", TileConstants::isRailAny, RAILHPOWERV),
        doesNotConnect("any rail", TileConstants::isRailAny, HPOWER),
        connects("rail line", TileConstants::isRailLine, RAILHPOWERV),
        connects("rail line", TileConstants::isRailLine, TileConstants.LASTRAIL),
        doesNotConnect("rail line", TileConstants::isRailLine, HPOWER),
        connects("dynamic rail", TileConstants::isRailDynamic, LHRAIL),
        doesNotConnect("dynamic rail", TileConstants::isRailDynamic, HRAIL),
        connects("dynamic wire", TileConstants::isWireDynamic, LHPOWER),
        doesNotConnect("dynamic wire", TileConstants::isWireDynamic, HPOWER),
        connects("road east", TileConstants::roadConnectsEast, ROADS),
        connects("road east", TileConstants::roadConnectsEast, VRAILROAD),
        doesNotConnect("road east", TileConstants::roadConnectsEast, VBRIDGE),
        connects("road west", TileConstants::roadConnectsWest, ROADS),
        doesNotConnect("road west", TileConstants::roadConnectsWest, DIRT),
        connects("road north", TileConstants::roadConnectsNorth, HRAILROAD),
        doesNotConnect("road north", TileConstants::roadConnectsNorth, HBRIDGE),
        connects("road south", TileConstants::roadConnectsSouth, ROADS),
        doesNotConnect("road south", TileConstants::roadConnectsSouth, HBRIDGE),
        connects("rail east", TileConstants::railConnectsEast, HRAIL),
        doesNotConnect("rail east", TileConstants::railConnectsEast, VRAIL),
        connects("rail west", TileConstants::railConnectsWest, HRAIL),
        doesNotConnect("rail west", TileConstants::railConnectsWest, DIRT),
        connects("rail north", TileConstants::railConnectsNorth, VRAIL),
        doesNotConnect("rail north", TileConstants::railConnectsNorth, HRAIL),
        connects("rail south", TileConstants::railConnectsSouth, VRAIL),
        doesNotConnect("rail south", TileConstants::railConnectsSouth, HRAILROAD),
        connects("wire east", TileConstants::wireConnectsEast, VPOWER),
        doesNotConnect("wire east", TileConstants::wireConnectsEast, HPOWER),
        connects("wire west", TileConstants::wireConnectsWest, VPOWER),
        doesNotConnect("wire west", TileConstants::wireConnectsWest, DIRT),
        connects("wire north", TileConstants::wireConnectsNorth, HPOWER),
        doesNotConnect("wire north", TileConstants::wireConnectsNorth, VPOWER),
        connects("wire south", TileConstants::wireConnectsSouth, HPOWER),
        doesNotConnect("wire south", TileConstants::wireConnectsSouth, VPOWER));
  }

  private static Arguments connects(String direction, IntPredicate query, int tile) {
    return Arguments.argumentSet(direction + " " + tile, query, tile, true);
  }

  private static Arguments doesNotConnect(String direction, IntPredicate query, int tile) {
    return Arguments.argumentSet("no " + direction + " " + tile, query, tile, false);
  }

  @ParameterizedTest
  @MethodSource("connections")
  void connectsTheTileToItsNeighbor(IntPredicate query, int tile, boolean expected) {
    assertThat(query.test(tile)).isEqualTo(expected);
  }

  @Test
  void neutralizingARoadRemovesItsTraffic() {
    assertThat((int) TileConstants.neutralizeRoad(LTRFBASE + 2)).isEqualTo(ROADS);
  }

  @Test
  void neutralizingLeavesOtherTilesAlone() {
    assertThat((int) TileConstants.neutralizeRoad(HPOWER)).isEqualTo(HPOWER);
  }

  @Test
  void aRoadReachingAllNeighborsIsAnIntersection() {
    assertThat((int) TileConstants.connectedRoad(ALL_NEIGHBORS))
        .isEqualTo(TileConstants.INTERSECTION);
  }

  @Test
  void aRailWithoutNeighborsRunsHorizontally() {
    assertThat((int) TileConstants.connectedRail(0)).isEqualTo(LHRAIL);
  }

  @Test
  void aWireWithoutNeighborsRunsHorizontally() {
    assertThat((int) TileConstants.connectedWire(0)).isEqualTo(LHPOWER);
  }
}
