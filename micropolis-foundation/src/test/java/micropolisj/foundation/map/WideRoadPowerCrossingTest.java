package micropolisj.foundation.map;

import static micropolisj.foundation.map.TileConstants.HROADPOWER;
import static micropolisj.foundation.map.TileConstants.VROADPOWER;
import static micropolisj.foundation.map.TileConstants.WIDE_HROADPOWER;
import static micropolisj.foundation.map.TileConstants.WIDE_VROADPOWER;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.function.IntPredicate;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/** The crossings of a wide road with a power line behave as those of a normal road. */
class WideRoadPowerCrossingTest {

  private static IntStream crossings() {
    return IntStream.of(WIDE_HROADPOWER, WIDE_VROADPOWER);
  }

  private static Stream<IntPredicate> connections() {
    return Stream.of(
        TileConstants::roadConnectsNorth,
        TileConstants::roadConnectsEast,
        TileConstants::roadConnectsSouth,
        TileConstants::roadConnectsWest,
        TileConstants::wireConnectsNorth,
        TileConstants::wireConnectsEast,
        TileConstants::wireConnectsSouth,
        TileConstants::wireConnectsWest);
  }

  @ParameterizedTest
  @MethodSource("connections")
  void joinTheNeighborsThatTheNormalCrossingsJoin(IntPredicate connects) {
    assertThat(crossings().mapToObj(connects::test))
        .containsExactly(connects.test(HROADPOWER), connects.test(VROADPOWER));
  }

  @Test
  void areWideRoadsThatConductPower() {
    assertThat(crossings())
        .allMatch(TileConstants::isWideRoad)
        .allMatch(TileConstants::isRoad)
        .allMatch(TileConstants::isConductive);
  }

  @Test
  void keepTheirShapeBesideNewRoads() {
    assertThat(crossings()).noneMatch(TileConstants::isRoadDynamic);
  }

  @Test
  void standInForTheNormalCrossings() {
    assertThat(crossings().map(TileConstants::standInOf).toArray())
        .containsExactly(HROADPOWER, VROADPOWER);
  }

  @Test
  void areDescribedAsWideRoads() {
    assertThat(crossings().map(TileConstants::getDescriptionNumber)).containsOnly(39);
  }

  @Test
  void floodAndBurnLikeRoads() {
    assertThat(crossings())
        .allMatch(TileConstants::isFloodable)
        .allMatch(TileConstants::isCombustible);
  }
}
