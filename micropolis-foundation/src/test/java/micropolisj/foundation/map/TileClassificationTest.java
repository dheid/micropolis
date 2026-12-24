package micropolisj.foundation.map;

import static micropolisj.foundation.map.TileConstants.BRWV;
import static micropolisj.foundation.map.TileConstants.DIRT;
import static micropolisj.foundation.map.TileConstants.FIRE;
import static micropolisj.foundation.map.TileConstants.FLOOD;
import static micropolisj.foundation.map.TileConstants.HBRIDGE;
import static micropolisj.foundation.map.TileConstants.HOUSE;
import static micropolisj.foundation.map.TileConstants.HPOWER;
import static micropolisj.foundation.map.TileConstants.HRAILROAD;
import static micropolisj.foundation.map.TileConstants.INDCLR;
import static micropolisj.foundation.map.TileConstants.LHPOWER;
import static micropolisj.foundation.map.TileConstants.LOMASK;
import static micropolisj.foundation.map.TileConstants.POWERBASE;
import static micropolisj.foundation.map.TileConstants.RESCLR;
import static micropolisj.foundation.map.TileConstants.RIVEDGE;
import static micropolisj.foundation.map.TileConstants.RIVER;
import static micropolisj.foundation.map.TileConstants.ROADBASE;
import static micropolisj.foundation.map.TileConstants.ROADS;
import static micropolisj.foundation.map.TileConstants.RUBBLE;
import static micropolisj.foundation.map.TileConstants.TINYEXP;
import static micropolisj.foundation.map.TileConstants.WIDE_ROADS;
import static micropolisj.foundation.map.TileConstants.WOODS;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.function.IntPredicate;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/** Which kind of tile a tile number is, as the simulation and the map drawing ask it. */
class TileClassificationTest {

  /** A tile number that tiles.rc does not define. */
  private static final int UNKNOWN_TILE = LOMASK;

  private static Stream<Arguments> classifications() {
    return Stream.of(
        classification("auto-bulldozable for lines", TileConstants::canAutoBulldozeRrw, RUBBLE),
        classification("auto-bulldozable for lines", TileConstants::canAutoBulldozeRrw, TINYEXP),
        rejection("auto-bulldozable for lines", TileConstants::canAutoBulldozeRrw, DIRT),
        classification(
            "auto-bulldozable for zones", TileClassificationTest::canAutoBulldozeZ, LHPOWER),
        classification(
            "auto-bulldozable for zones", TileClassificationTest::canAutoBulldozeZ, TINYEXP),
        rejection("auto-bulldozable for zones", TileClassificationTest::canAutoBulldozeZ, RESCLR),
        classification("animated", TileConstants::isAnimated, FIRE),
        rejection("animated", TileConstants::isAnimated, DIRT),
        rejection("animated", TileConstants::isAnimated, UNKNOWN_TILE),
        classification("arsonable", TileConstants::isArsonable, HOUSE),
        rejection("arsonable", TileConstants::isArsonable, RESCLR),
        classification("conductive", TileConstants::isConductive, HPOWER),
        rejection("conductive", TileConstants::isConductive, DIRT),
        rejection("conductive", TileConstants::isConductive, UNKNOWN_TILE),
        classification("indestructible", TileConstants::isIndestructible, RUBBLE),
        rejection("indestructible", TileConstants::isIndestructible, ROADS),
        classification("indestructible for zones", TileConstants::isIndestructible2, FLOOD),
        rejection("indestructible for zones", TileConstants::isIndestructible2, RUBBLE),
        classification("over water", TileConstants::isOverWater, HBRIDGE),
        rejection("over water", TileConstants::isOverWater, ROADS),
        rejection("over water", TileConstants::isOverWater, UNKNOWN_TILE),
        classification("rubble", TileConstants::isRubble, RUBBLE),
        rejection("rubble", TileConstants::isRubble, FLOOD),
        classification("tree", TileClassificationTest::isTree, WOODS),
        rejection("tree", TileClassificationTest::isTree, RUBBLE),
        classification("vulnerable", TileConstants::isVulnerable, HOUSE),
        rejection("vulnerable", TileConstants::isVulnerable, RESCLR),
        rejection("vulnerable", TileConstants::isVulnerable, ROADS),
        classification("wet", TileConstants::checkWet, POWERBASE),
        classification("wet", TileConstants::checkWet, BRWV),
        rejection("wet", TileConstants::checkWet, ROADS),
        classification("constructed", TileConstants::isConstructed, ROADBASE),
        rejection("constructed", TileConstants::isConstructed, FIRE),
        classification("river edge", TileConstants::isRiverEdge, RIVEDGE),
        rejection("river edge", TileConstants::isRiverEdge, RIVER),
        classification("clear residential zone", TileConstants::isResidentialClear, RESCLR),
        rejection("clear residential zone", TileConstants::isResidentialClear, HOUSE),
        classification("any zone", TileConstants::isZoneAny, RESCLR),
        rejection("any zone", TileConstants::isZoneAny, HRAILROAD),
        rejection("any zone", TileConstants::isZoneAny, WIDE_ROADS),
        classification("zone center", TileConstants::isZoneCenter, INDCLR),
        rejection("zone center", TileConstants::isZoneCenter, HOUSE),
        rejection("zone center", TileConstants::isZoneCenter, UNKNOWN_TILE));
  }

  private static boolean isTree(int tile) {
    return TileConstants.isTree((char) tile);
  }

  private static boolean canAutoBulldozeZ(int tile) {
    return TileConstants.canAutoBulldozeZ((char) tile);
  }

  private static Arguments classification(String kind, IntPredicate query, int tile) {
    return Arguments.argumentSet(kind + " " + tile, query, tile, true);
  }

  private static Arguments rejection(String kind, IntPredicate query, int tile) {
    return Arguments.argumentSet("not " + kind + " " + tile, query, tile, false);
  }

  @ParameterizedTest
  @MethodSource("classifications")
  void classifiesTheTile(IntPredicate query, int tile, boolean expected) {
    assertThat(query.test(tile)).isEqualTo(expected);
  }
}
