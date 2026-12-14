package micropolisj.engine.tool;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.engine.Micropolis;
import micropolisj.engine.TestTown;
import micropolisj.engine.map.TileConstants;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Wires, rails and roads laid over water connect to a matching neighbour or fail. */
class ToolsOnWaterTest {

  private static final int X = 50;
  private static final int Y = 50;

  private static Micropolis riverWithNeighbour(MicropolisTool neighbourTool, int dx, int dy) {
    Micropolis city = TestTown.flatCity(1);
    city.getCityMap().setTile(X, Y, TileConstants.RIVER);
    TestTown.buildOk(city, neighbourTool, X + dx, Y + dy);
    return city;
  }

  @ParameterizedTest(name = "{0} next to {1},{2} over water runs {3}")
  @CsvSource({
    "WIRE, 1, 0, 209",
    "WIRE, -1, 0, 209",
    "WIRE, 0, 1, 208",
    "WIRE, 0, -1, 208",
    "RAIL, 1, 0, 224",
    "RAIL, -1, 0, 224",
    "RAIL, 0, 1, 225",
    "RAIL, 0, -1, 225",
    "ROADS, 1, 0, 64",
    "ROADS, -1, 0, 64",
    "ROADS, 0, 1, 65",
    "ROADS, 0, -1, 65"
  })
  void toolOverWaterConnectsToItsOwnKind(MicropolisTool tool, int dx, int dy, int expectedTile) {
    Micropolis city = riverWithNeighbour(tool, dx, dy);

    TestTown.buildOk(city, tool, X, Y);

    assertThat((int) city.getCityMap().getTile(X, Y)).isEqualTo(expectedTile);
  }

  @ParameterizedTest(name = "{0} over water next to {1} is refused")
  @CsvSource({
    "WIRE, RAIL",
    "WIRE, ROADS",
    "RAIL, WIRE",
    "RAIL, ROADS",
    "ROADS, WIRE",
    "ROADS, RAIL"
  })
  void toolOverWaterIsRefusedNextToOtherKinds(MicropolisTool tool, MicropolisTool neighbour) {
    Micropolis city = riverWithNeighbour(neighbour, 1, 0);

    assertThat(TestTown.build(city, tool, X, Y)).isEqualTo(ToolResult.NONE);
  }

  @ParameterizedTest(name = "refused {0} next to {1} leaves the water")
  @CsvSource({
    "WIRE, RAIL",
    "WIRE, ROADS",
    "RAIL, WIRE",
    "RAIL, ROADS",
    "ROADS, WIRE",
    "ROADS, RAIL"
  })
  void refusedToolLeavesTheWater(MicropolisTool tool, MicropolisTool neighbour) {
    Micropolis city = riverWithNeighbour(neighbour, 1, 0);

    TestTown.build(city, tool, X, Y);

    assertThat((int) city.getCityMap().getTile(X, Y)).isEqualTo(TileConstants.RIVER);
  }

  @ParameterizedTest(name = "{0} over empty water is refused")
  @CsvSource({"WIRE", "RAIL", "ROADS"})
  void toolOverIsolatedWaterIsRefused(MicropolisTool tool) {
    Micropolis city = TestTown.flatCity(1);
    city.getCityMap().setTile(X, Y, TileConstants.RIVER);

    assertThat(TestTown.build(city, tool, X, Y)).isEqualTo(ToolResult.NONE);
  }
}
