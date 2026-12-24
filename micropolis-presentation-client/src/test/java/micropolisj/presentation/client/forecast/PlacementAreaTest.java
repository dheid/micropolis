package micropolisj.presentation.client.forecast;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.CityRect;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** The ground that a placement would cover, which the map outlines. */
class PlacementAreaTest {

  private static CityRect area(MicropolisTool tool, int endX, int endY) {
    return new Placement(tool, 10, 10, endX, endY, /* straight= */ false).area();
  }

  @Test
  void centersABuildingOnItsTile() {
    assertThat(area(MicropolisTool.POLICE, 10, 10)).isEqualTo(new CityRect(9, 9, 3, 3));
  }

  @Test
  void coversTheDraggedParks() {
    assertThat(area(MicropolisTool.PARK, 8, 12)).isEqualTo(new CityRect(8, 10, 3, 3));
  }
}
