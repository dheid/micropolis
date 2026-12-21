package micropolisj.presentation.client.maplook;

import static micropolisj.foundation.map.TileConstants.ROADS;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class FlowMapTest {
  private static final int BUSY = 200;

  @Test
  void hasTwoPixelsForEveryTile() {
    assertThat(new FlowPixels(new RoadMap(), BUSY).size())
        .isEqualTo(RoadMap.SIZE * RoadMap.SIZE * 2);
  }

  @Test
  void writesTheDensityOfARoadAsSpacingSpeedAndOpacity() {
    FlowPixels pixels = new FlowPixels(new RoadMap().road(5, 3, 7), BUSY);

    assertThat(pixels.look(5, 5))
        .isEqualTo(
            0xff000000
                | Math.round(FlowLines.spacing(BUSY) / FlowLines.MAX_SPACING * 255) << 16
                | FlowLines.cyclesPerPeriod(BUSY) << 8
                | Math.round(FlowLines.opacity(BUSY) * 255));
  }

  @Test
  void drawsNothingOnARoadWithLittleTraffic() {
    FlowPixels pixels = new FlowPixels(new RoadMap().road(5, 3, 7), FlowLines.MIN_DENSITY - 1);

    assertThat(pixels.look(5, 5)).isZero();
  }

  @Test
  void drawsNothingOffTheRoads() {
    assertThat(new FlowPixels(new RoadMap().road(5, 3, 7), BUSY).look(5, 9)).isZero();
  }

  @Test
  void drawsNothingOnARoadThatLeadsNowhere() {
    assertThat(new FlowPixels(new RoadMap().set(5, 5, ROADS), BUSY).look(5, 5)).isZero();
  }
}
