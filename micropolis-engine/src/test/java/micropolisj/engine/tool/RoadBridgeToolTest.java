package micropolisj.engine.tool;

import static micropolisj.engine.map.TileConstants.CHANNEL;
import static micropolisj.engine.map.TileConstants.HBRIDGE;
import static micropolisj.engine.map.TileConstants.RIVER;
import static micropolisj.engine.map.TileConstants.ROADS;
import static micropolisj.engine.map.TileConstants.VBRIDGE;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.engine.Micropolis;
import micropolisj.engine.TestTown;
import org.junit.jupiter.api.Test;

/** Characterization tests for the bridges built by the road tool. */
class RoadBridgeToolTest {

  private static final int X = 30;
  private static final int Y = 30;

  private static int fundsSpentBuildingAt(Micropolis city, MicropolisTool tool) {
    int before = city.getBudget().getTotalFunds();
    tool.beginStroke(city.getToolTarget(), X, Y).apply();
    return before - city.getBudget().getTotalFunds();
  }

  @Test
  void roadNextToARoadOverWaterBuildsAHorizontalBridgeForFiftyFunds() {
    Micropolis city = TestTown.flatCity(5);
    city.getCityMap().setTile(X - 1, Y, ROADS);
    city.getCityMap().setTile(X, Y, RIVER);

    assertThat(fundsSpentBuildingAt(city, MicropolisTool.ROADS)).isEqualTo(50);
  }

  @Test
  void roadNextToARoadOverWaterTurnsTheWaterIntoABridgeTile() {
    Micropolis city = TestTown.flatCity(6);
    city.getCityMap().setTile(X - 1, Y, ROADS);
    city.getCityMap().setTile(X, Y, RIVER);

    MicropolisTool.ROADS.beginStroke(city.getToolTarget(), X, Y).apply();

    assertThat(city.getCityMap().getTile(X, Y)).isEqualTo(HBRIDGE);
  }

  @Test
  void roadOverChannelWithRoadToTheSouthBuildsAVerticalBridge() {
    Micropolis city = TestTown.flatCity(7);
    city.getCityMap().setTile(X, Y + 1, VBRIDGE);
    city.getCityMap().setTile(X, Y, CHANNEL);

    MicropolisTool.ROADS.beginStroke(city.getToolTarget(), X, Y).apply();

    assertThat(city.getCityMap().getTile(X, Y)).isEqualTo(VBRIDGE);
  }

  @Test
  void roadOnWaterWithoutAnAdjacentRoadIsRejected() {
    Micropolis city = TestTown.flatCity(8);
    city.getCityMap().setTile(X, Y, RIVER);

    ToolResult result = MicropolisTool.ROADS.beginStroke(city.getToolTarget(), X, Y).apply();

    assertThat(result).isEqualTo(ToolResult.NONE);
  }

  @Test
  void roadOnWaterWithoutAnAdjacentRoadLeavesTheWaterAlone() {
    Micropolis city = TestTown.flatCity(9);
    city.getCityMap().setTile(X, Y, RIVER);

    MicropolisTool.ROADS.beginStroke(city.getToolTarget(), X, Y).apply();

    assertThat(city.getCityMap().getTile(X, Y)).isEqualTo(RIVER);
  }
}
