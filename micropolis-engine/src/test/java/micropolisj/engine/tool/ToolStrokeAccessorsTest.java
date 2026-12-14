package micropolisj.engine.tool;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.engine.Micropolis;
import micropolisj.engine.TestTown;
import org.junit.jupiter.api.Test;

class ToolStrokeAccessorsTest {

  private static ToolStroke roadStroke(Micropolis city) {
    return MicropolisTool.ROADS.beginStroke(city.getToolTarget(), 10, 10);
  }

  @Test
  void strokeEndpointsCanBeMoved() {
    ToolStroke stroke = roadStroke(TestTown.flatCity(6));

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
    assertThat(roadStroke(TestTown.flatCity(6)).getTool()).isEqualTo(MicropolisTool.ROADS);
  }
}
