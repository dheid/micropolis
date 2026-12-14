package micropolisj.engine.tool;

import static micropolisj.engine.map.TileConstants.DIRT;
import static micropolisj.engine.map.TileConstants.RIVER;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.IntStream;
import micropolisj.engine.Micropolis;
import micropolisj.engine.TestTown;
import micropolisj.engine.map.TileConstants;
import org.junit.jupiter.api.Test;

/** Dragging roads, rails and wires. */
class LineStrokeTest {

  private static ToolResult drag(
      Micropolis city, MicropolisTool tool, int x, int y, int xdest, int ydest) {
    ToolStroke stroke = tool.beginStroke(city.getToolTarget(), x, y);
    stroke.dragTo(xdest, ydest);
    return stroke.apply();
  }

  private static Micropolis cityWithRiver() {
    Micropolis city = TestTown.flatCity(1);
    for (int x = 20; x < 30; x++) {
      city.getCityMap().setTile(x, 30, RIVER);
    }
    return city;
  }

  @Test
  void draggingARoadSucceeds() {
    Micropolis city = TestTown.flatCity(1);

    assertThat(drag(city, MicropolisTool.ROADS, 20, 30, 40, 30)).isEqualTo(ToolResult.SUCCESS);
  }

  @Test
  void draggingARoadBuildsALine() {
    Micropolis city = TestTown.flatCity(1);

    drag(city, MicropolisTool.ROADS, 20, 30, 40, 30);

    assertThat(IntStream.rangeClosed(20, 40))
        .allMatch(x -> TileConstants.isRoadAny(city.getCityMap().getTile(x, 30)));
  }

  @Test
  void roadsConnectAtCrossings() {
    Micropolis city = TestTown.flatCity(1);
    drag(city, MicropolisTool.ROADS, 20, 30, 40, 30);

    drag(city, MicropolisTool.ROADS, 30, 20, 30, 40);

    assertThat(IntStream.of(25, 30, 35))
        .allMatch(y -> TileConstants.isRoadAny(city.getCityMap().getTile(30, y)));
  }

  @Test
  void railLinesCanBeDragged() {
    Micropolis city = TestTown.flatCity(1);

    drag(city, MicropolisTool.RAIL, 20, 30, 30, 30);

    assertThat(TileConstants.isRailAny(city.getCityMap().getTile(25, 30))).isTrue();
  }

  @Test
  void wireLinesCanBeDragged() {
    Micropolis city = TestTown.flatCity(1);

    drag(city, MicropolisTool.WIRE, 20, 35, 30, 35);

    assertThat(city.getCityMap().getTile(25, 35)).isNotEqualTo(DIRT);
  }

  @Test
  void roadOverWaterSucceeds() {
    Micropolis city = cityWithRiver();

    assertThat(drag(city, MicropolisTool.ROADS, 15, 30, 35, 30)).isEqualTo(ToolResult.SUCCESS);
  }

  @Test
  void roadOverWaterReachesBothBanks() {
    Micropolis city = cityWithRiver();

    drag(city, MicropolisTool.ROADS, 15, 30, 35, 30);

    assertThat(IntStream.of(15, 35))
        .allMatch(x -> TileConstants.isRoadAny(city.getCityMap().getTile(x, 30)));
  }

  @Test
  void roadOverWaterChargesMoney() {
    Micropolis city = cityWithRiver();
    int funds = city.getBudget().getTotalFunds();

    drag(city, MicropolisTool.ROADS, 15, 30, 35, 30);

    assertThat(city.getBudget().getTotalFunds()).isLessThan(funds);
  }
}
