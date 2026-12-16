package micropolisj.gameplay.tool;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.City;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.api.Test;

class ToolStrokeAccessorsTest {

  private static ToolStroke roadStroke(City city) {
    return MicropolisTool.ROADS.beginStroke(city.getToolTarget(), 10, 10);
  }

  @Test
  void strokeEndpointsCanBeMoved() {
    ToolStroke stroke = roadStroke(TownFixture.flatCity(6));

    stroke.setXpos(11);
    stroke.setYpos(12);
    stroke.setXdest(13);
    stroke.setYdest(14);

    assertThat(stroke)
        .extracting(
            ToolStroke::getXpos, ToolStroke::getYpos, ToolStroke::getXdest, ToolStroke::getYdest)
        .containsExactly(11, 12, 13, 14);
  }

  @Test
  void strokeKnowsItsTool() {
    assertThat(roadStroke(TownFixture.flatCity(6)).getTool()).isEqualTo(MicropolisTool.ROADS);
  }
}
