package micropolisj.gameplay.tool;

import static micropolisj.foundation.map.TileConstants.DIRT;
import static micropolisj.foundation.map.TileConstants.RIVER;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.IntStream;
import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.City;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.api.Test;

/** Dragging roads, rails and wires. */
class LineStrokeTest {

  private static ToolResult drag(
      City city, MicropolisTool tool, int x, int y, int xdest, int ydest) {
    ToolStroke stroke = tool.beginStroke(city.getToolTarget(), x, y);
    stroke.dragTo(xdest, ydest);
    return stroke.apply();
  }

  private static City cityWithRiver() {
    City city = TownFixture.flatCity(1);
    for (int x = 20; x < 30; x++) {
      city.getCityMap().setTile(x, 30, RIVER);
    }
    return city;
  }

  @Test
  void draggingARoadSucceeds() {
    City city = TownFixture.flatCity(1);

    assertThat(drag(city, MicropolisTool.ROADS, 20, 30, 40, 30)).isEqualTo(ToolResult.SUCCESS);
  }

  @Test
  void draggingARoadBuildsALine() {
    City city = TownFixture.flatCity(1);

    drag(city, MicropolisTool.ROADS, 20, 30, 40, 30);

    assertThat(IntStream.rangeClosed(20, 40))
        .allMatch(x -> TileConstants.isRoadAny(city.getCityMap().getTile(x, 30)));
  }

  @Test
  void roadsConnectAtCrossings() {
    City city = TownFixture.flatCity(1);
    drag(city, MicropolisTool.ROADS, 20, 30, 40, 30);

    drag(city, MicropolisTool.ROADS, 30, 20, 30, 40);

    assertThat(IntStream.of(25, 30, 35))
        .allMatch(y -> TileConstants.isRoadAny(city.getCityMap().getTile(30, y)));
  }

  @Test
  void railLinesCanBeDragged() {
    City city = TownFixture.flatCity(1);

    drag(city, MicropolisTool.RAIL, 20, 30, 30, 30);

    assertThat(TileConstants.isRailAny(city.getCityMap().getTile(25, 30))).isTrue();
  }

  @Test
  void wireLinesCanBeDragged() {
    City city = TownFixture.flatCity(1);

    drag(city, MicropolisTool.WIRE, 20, 35, 30, 35);

    assertThat(city.getCityMap().getTile(25, 35)).isNotEqualTo(DIRT);
  }

  @Test
  void roadOverWaterSucceeds() {
    City city = cityWithRiver();

    assertThat(drag(city, MicropolisTool.ROADS, 15, 30, 35, 30)).isEqualTo(ToolResult.SUCCESS);
  }

  @Test
  void roadOverWaterReachesBothBanks() {
    City city = cityWithRiver();

    drag(city, MicropolisTool.ROADS, 15, 30, 35, 30);

    assertThat(IntStream.of(15, 35))
        .allMatch(x -> TileConstants.isRoadAny(city.getCityMap().getTile(x, 30)));
  }

  @Test
  void roadOverWaterChargesMoney() {
    City city = cityWithRiver();
    int funds = city.getBudget().getTotalFunds();

    drag(city, MicropolisTool.ROADS, 15, 30, 35, 30);

    assertThat(city.getBudget().getTotalFunds()).isLessThan(funds);
  }
}
