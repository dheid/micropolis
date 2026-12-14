package micropolisj.engine.tool;

import static micropolisj.engine.map.TileConstants.DIRT;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.engine.Micropolis;
import micropolisj.engine.TestTown;
import org.junit.jupiter.api.Test;

/** A dragged road covers a straight row or column. */
class RoadStrokeShapeTest {

  private static final int X = 30;
  private static final int Y = 30;

  @Test
  void dragMoreHorizontallyThanVerticallyConstrainsTheStrokeToARow() {
    Micropolis city = TestTown.flatCity(13);
    ToolStroke stroke = MicropolisTool.ROADS.beginStroke(city.getToolTarget(), X, Y);

    stroke.dragTo(X + 10, Y + 3);

    assertThat(stroke.getBounds().getHeight()).isEqualTo(1);
  }

  @Test
  void dragMoreVerticallyThanHorizontallyConstrainsTheStrokeToAColumn() {
    Micropolis city = TestTown.flatCity(14);
    ToolStroke stroke = MicropolisTool.ROADS.beginStroke(city.getToolTarget(), X, Y);

    stroke.dragTo(X + 3, Y + 10);

    assertThat(stroke.getBounds().getWidth()).isEqualTo(1);
  }

  @Test
  void draggingBackwardsCoversTheSameRowAsDraggingForwards() {
    Micropolis city = TestTown.flatCity(15);
    ToolStroke stroke = MicropolisTool.ROADS.beginStroke(city.getToolTarget(), X, Y);

    stroke.dragTo(X - 10, Y);

    assertThat(stroke.getBounds().getWidth()).isEqualTo(11);
  }

  @Test
  void roadStrokeLeavesNoDirtOnTheDraggedTiles() {
    Micropolis city = TestTown.flatCity(16);
    ToolStroke stroke = MicropolisTool.ROADS.beginStroke(city.getToolTarget(), X, Y);
    stroke.dragTo(X + 4, Y);

    stroke.apply();

    assertThat(TestTown.countTiles(city, DIRT, DIRT))
        .isEqualTo(city.getCityMap().getWidth() * city.getCityMap().getHeight() - 5);
  }
}
