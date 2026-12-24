package micropolisj.foundation.map;

import static micropolisj.foundation.map.TileConstants.HTRFBASE;
import static micropolisj.foundation.map.TileConstants.LAST_WIDE_ROAD;
import static micropolisj.foundation.map.TileConstants.LTRFBASE;
import static micropolisj.foundation.map.TileConstants.ROADBASE;
import static micropolisj.foundation.map.TileConstants.ROADS;
import static micropolisj.foundation.map.TileConstants.VROADPOWER;
import static micropolisj.foundation.map.TileConstants.WIDE_HEAVY_TRAFFIC;
import static micropolisj.foundation.map.TileConstants.WIDE_LIGHT_TRAFFIC;
import static micropolisj.foundation.map.TileConstants.WIDE_ROADS;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

/** The tiles of the wide road with cars are wide roads that show their traffic in a loop. */
class WideRoadCarsTest {
  private static final int IMAGES = 8;
  private static final int PITCH = 16;
  private static final int SHAPES = LAST_WIDE_ROAD - WIDE_ROADS + 1;

  /** Every image of light and heavy traffic, the shapes of one image after the other. */
  private static IntStream busy() {
    return IntStream.range(0, IMAGES)
        .flatMap(image -> shapesFrom(WIDE_LIGHT_TRAFFIC + image * PITCH));
  }

  private static IntStream shapesFrom(int first) {
    return IntStream.range(first, first + SHAPES);
  }

  private static int[] forEveryImage(int first) {
    return IntStream.range(0, IMAGES).flatMap(image -> shapesFrom(first)).toArray();
  }

  @Test
  void areWideRoads() {
    assertThat(busy()).allMatch(TileConstants::isWideRoad).allMatch(TileConstants::isRoad);
  }

  @Test
  void leaveTheNumbersBetweenTheImagesFree() {
    assertThat(IntStream.of(WIDE_LIGHT_TRAFFIC - 1, WIDE_LIGHT_TRAFFIC + SHAPES))
        .noneMatch(TileConstants::isWideRoad);
  }

  @Test
  void haveTheShapesOfTheNormalRoads() {
    assertThat(busy().map(TileConstants::normalRoadOf).toArray())
        .containsExactly(forEveryImage(ROADS));
  }

  @Test
  void areTheWideRoadWithoutTheirCars() {
    assertThat(busy().map(TileConstants::neutralizeRoad).toArray())
        .containsExactly(forEveryImage(WIDE_ROADS));
  }

  @Test
  void keepTheAttributesOfTheWideRoad() {
    assertThat(busy())
        .allMatch(tile -> TileConstants.getDescriptionNumber(tile) == 39)
        .allMatch(TileConstants::isFloodable)
        .allMatch(tile -> TileConstants.getPollutionValue(tile) == 0);
  }

  @Test
  void conductPowerUnderAPowerLineOnly() {
    assertThat(busy().filter(TileConstants::isConductive).map(TileConstants::normalRoadOf))
        .hasSize(2 * IMAGES)
        .allMatch(road -> road == VROADPOWER || road == VROADPOWER - 1);
  }

  @Test
  void standInForTheNormalRoadsWithTheSameTraffic() {
    assertThat(
            IntStream.concat(shapesFrom(WIDE_LIGHT_TRAFFIC), shapesFrom(WIDE_HEAVY_TRAFFIC))
                .map(TileConstants::standInOf)
                .toArray())
        .containsExactly(
            IntStream.concat(
                    shapesFrom(LTRFBASE + ROADS - ROADBASE),
                    shapesFrom(HTRFBASE + ROADS - ROADBASE))
                .toArray());
  }
}
