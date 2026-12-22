package micropolisj.presentation.client.maplook;

import static micropolisj.foundation.map.TileConstants.INTERSECTION;
import static micropolisj.foundation.map.TileConstants.ROADS;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class FlowMapAxesTest {
  private static final int BUSY = 200;
  private static final int HORIZONTAL = 0xffff0000;
  private static final int VERTICAL = 0xff00ff00;
  private static final int BOTH = 0xffffff00;

  @Test
  void runsTheDashesAlongAHorizontalRoad() {
    assertThat(new FlowPixels(new RoadMap().road(5, 3, 7), BUSY).axes(5, 5)).isEqualTo(HORIZONTAL);
  }

  @Test
  void runsTheDashesAlongAVerticalRoad() {
    RoadMap map = new RoadMap().set(5, 4, ROADS + 1).set(5, 5, ROADS + 1).set(5, 6, ROADS + 1);

    assertThat(new FlowPixels(map, BUSY).axes(5, 5)).isEqualTo(VERTICAL);
  }

  @Test
  void runsTheDashesBothWaysAtACrossing() {
    RoadMap map =
        new RoadMap()
            .road(5, 3, 7)
            .set(5, 5, INTERSECTION)
            .set(5, 4, ROADS + 1)
            .set(5, 6, ROADS + 1);

    assertThat(new FlowPixels(map, BUSY).axes(5, 5)).isEqualTo(BOTH);
  }
}
