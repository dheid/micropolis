package micropolisj.foundation.map;

import static micropolisj.foundation.map.TileConstants.LAST_WIDE_TRAFFIC;
import static micropolisj.foundation.map.TileConstants.WIDE_HEAVY_TRAFFIC;
import static micropolisj.foundation.map.TileConstants.WIDE_LIGHT_TRAFFIC;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

/** The images of the wide road with cars. */
class WideRoadCarLoopTest {
  private static final int PITCH = 16;

  @Test
  void moveTheirCarsInALoopOfFourImages() {
    assertThat(
            IntStream.rangeClosed(WIDE_LIGHT_TRAFFIC, LAST_WIDE_TRAFFIC)
                .filter(TileConstants::isWideRoad))
        .allMatch(tile -> TileLoops.lengthOf(tile) == 4);
  }

  @Test
  void keepTheirShapeAndTrafficWhileTheCarsMove() {
    assertThat(
            IntStream.range(0, 4)
                .map(frames -> TileLoops.imageAfter(WIDE_HEAVY_TRAFFIC, frames))
                .sorted()
                .toArray())
        .containsExactly(
            WIDE_HEAVY_TRAFFIC,
            WIDE_HEAVY_TRAFFIC + PITCH,
            WIDE_HEAVY_TRAFFIC + 2 * PITCH,
            WIDE_HEAVY_TRAFFIC + 3 * PITCH);
  }

  @Test
  void drawCarsOverTheWideRoad() {
    assertThat(TileFrames.load().layersOf(WIDE_LIGHT_TRAFFIC))
        .containsExactly(new TileFrame("wide_roads", 0, 0), new TileFrame("wide_traffic", 0, 0));
  }
}
