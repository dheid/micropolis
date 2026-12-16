package micropolisj.gameplay.tool;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.CityRect;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ToolStrokeBoundsTest {

  @ParameterizedTest
  @CsvSource({
    "BULLDOZER, 14, 14, 10, 10, 5, 5",
    "BULLDOZER, 6, 6, 6, 6, 5, 5",
    "RESIDENTIAL, 16, 16, 9, 9, 9, 9",
    "RESIDENTIAL, 4, 4, 3, 3, 9, 9"
  })
  void boundsCoverTheDraggedArea(
      MicropolisTool tool, int toX, int toY, int left, int top, int width, int height) {
    ToolStroke stroke = tool.beginStroke(TownFixture.flatCity(1).getToolTarget(), 10, 10);
    stroke.dragTo(toX, toY);

    assertThat(stroke.getBounds()).isEqualTo(new CityRect(left, top, width, height));
  }

  @Test
  void locationIsTheStartOfTheStroke() {
    assertThat(
            MicropolisTool.ROADS
                .beginStroke(TownFixture.flatCity(1).getToolTarget(), 10, 12)
                .getLocation())
        .isEqualTo(new CityLocation(10, 12));
  }
}
