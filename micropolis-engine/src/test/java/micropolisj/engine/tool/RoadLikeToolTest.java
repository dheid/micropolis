package micropolisj.engine.tool;

import static micropolisj.engine.map.TileConstants.CHANNEL;
import static micropolisj.engine.map.TileConstants.DIRT;
import static micropolisj.engine.map.TileConstants.HBRIDGE;
import static micropolisj.engine.map.TileConstants.HRAILROAD;
import static micropolisj.engine.map.TileConstants.HROADPOWER;
import static micropolisj.engine.map.TileConstants.LHPOWER;
import static micropolisj.engine.map.TileConstants.LHRAIL;
import static micropolisj.engine.map.TileConstants.LVPOWER;
import static micropolisj.engine.map.TileConstants.LVRAIL;
import static micropolisj.engine.map.TileConstants.RAILHPOWERV;
import static micropolisj.engine.map.TileConstants.RAILVPOWERH;
import static micropolisj.engine.map.TileConstants.RIVER;
import static micropolisj.engine.map.TileConstants.ROADS;
import static micropolisj.engine.map.TileConstants.ROADS2;
import static micropolisj.engine.map.TileConstants.RUBBLE;
import static micropolisj.engine.map.TileConstants.VBRIDGE;
import static micropolisj.engine.map.TileConstants.VRAILROAD;
import static micropolisj.engine.map.TileConstants.VROADPOWER;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.Stream;
import micropolisj.engine.Micropolis;
import micropolisj.engine.TestTown;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/** Characterization tests for the road, rail and wire tools. */
class RoadLikeToolTest {

  private static final int X = 30;
  private static final int Y = 30;

  private static int fundsSpentBuildingAt(Micropolis city, MicropolisTool tool) {
    int before = city.getBudget().getTotalFunds();
    tool.beginStroke(city, X, Y).apply();
    return before - city.getBudget().getTotalFunds();
  }

  private static Stream<Arguments> tileOverlays() {
    return Stream.of(
        Arguments.of(MicropolisTool.ROADS, LHPOWER, VROADPOWER),
        Arguments.of(MicropolisTool.ROADS, LVPOWER, HROADPOWER),
        Arguments.of(MicropolisTool.ROADS, LHRAIL, HRAILROAD),
        Arguments.of(MicropolisTool.ROADS, LVRAIL, VRAILROAD),
        Arguments.of(MicropolisTool.RAIL, LHPOWER, RAILVPOWERH),
        Arguments.of(MicropolisTool.RAIL, LVPOWER, RAILHPOWERV),
        Arguments.of(MicropolisTool.RAIL, ROADS, VRAILROAD),
        Arguments.of(MicropolisTool.RAIL, ROADS2, HRAILROAD),
        Arguments.of(MicropolisTool.WIRE, ROADS, HROADPOWER),
        Arguments.of(MicropolisTool.WIRE, ROADS2, VROADPOWER),
        Arguments.of(MicropolisTool.WIRE, LHRAIL, RAILHPOWERV),
        Arguments.of(MicropolisTool.WIRE, LVRAIL, RAILVPOWERH));
  }

  @ParameterizedTest(name = "{0} on tile {1} gives tile {2}")
  @MethodSource("tileOverlays")
  void toolCrossesExistingInfrastructure(MicropolisTool tool, char existing, char expected) {
    Micropolis city = TestTown.flatCity(1);
    city.setTile(X, Y, existing);

    tool.beginStroke(city, X, Y).apply();

    assertThat(city.getTile(X, Y)).isEqualTo(expected);
  }

  @Test
  void roadOnDirtCostsTenFunds() {
    Micropolis city = TestTown.flatCity(2);

    assertThat(fundsSpentBuildingAt(city, MicropolisTool.ROADS)).isEqualTo(10);
  }

  @Test
  void railOnDirtCostsTwentyFunds() {
    Micropolis city = TestTown.flatCity(3);

    assertThat(fundsSpentBuildingAt(city, MicropolisTool.RAIL)).isEqualTo(20);
  }

  @Test
  void wireOnDirtCostsFiveFunds() {
    Micropolis city = TestTown.flatCity(4);

    assertThat(fundsSpentBuildingAt(city, MicropolisTool.WIRE)).isEqualTo(5);
  }

  @Test
  void roadNextToARoadOverWaterBuildsAHorizontalBridgeForFiftyFunds() {
    Micropolis city = TestTown.flatCity(5);
    city.setTile(X - 1, Y, ROADS);
    city.setTile(X, Y, RIVER);

    assertThat(fundsSpentBuildingAt(city, MicropolisTool.ROADS)).isEqualTo(50);
  }

  @Test
  void roadNextToARoadOverWaterTurnsTheWaterIntoABridgeTile() {
    Micropolis city = TestTown.flatCity(6);
    city.setTile(X - 1, Y, ROADS);
    city.setTile(X, Y, RIVER);

    MicropolisTool.ROADS.beginStroke(city, X, Y).apply();

    assertThat(city.getTile(X, Y)).isEqualTo(HBRIDGE);
  }

  @Test
  void roadOverChannelWithRoadToTheSouthBuildsAVerticalBridge() {
    Micropolis city = TestTown.flatCity(7);
    city.setTile(X, Y + 1, VBRIDGE);
    city.setTile(X, Y, CHANNEL);

    MicropolisTool.ROADS.beginStroke(city, X, Y).apply();

    assertThat(city.getTile(X, Y)).isEqualTo(VBRIDGE);
  }

  @Test
  void roadOnWaterWithoutAnAdjacentRoadIsRejected() {
    Micropolis city = TestTown.flatCity(8);
    city.setTile(X, Y, RIVER);

    ToolResult result = MicropolisTool.ROADS.beginStroke(city, X, Y).apply();

    assertThat(result).isEqualTo(ToolResult.NONE);
  }

  @Test
  void roadOnWaterWithoutAnAdjacentRoadLeavesTheWaterAlone() {
    Micropolis city = TestTown.flatCity(9);
    city.setTile(X, Y, RIVER);

    MicropolisTool.ROADS.beginStroke(city, X, Y).apply();

    assertThat(city.getTile(X, Y)).isEqualTo(RIVER);
  }

  @Test
  void autoBulldozeClearsRubbleAtOneExtraFund() {
    Micropolis city = TestTown.flatCity(10);
    city.setTile(X, Y, RUBBLE);

    assertThat(fundsSpentBuildingAt(city, MicropolisTool.ROADS)).isEqualTo(11);
  }

  @Test
  void withoutAutoBulldozeRoadOnRubbleIsRejected() {
    Micropolis city = TestTown.flatCity(11);
    city.getSettings().toggleAutoBulldoze();
    city.setTile(X, Y, RUBBLE);

    ToolResult result = MicropolisTool.ROADS.beginStroke(city, X, Y).apply();

    assertThat(result).isEqualTo(ToolResult.NONE);
  }

  @Test
  void withoutAutoBulldozeTheRubbleStaysInPlace() {
    Micropolis city = TestTown.flatCity(12);
    city.getSettings().toggleAutoBulldoze();
    city.setTile(X, Y, RUBBLE);

    MicropolisTool.ROADS.beginStroke(city, X, Y).apply();

    assertThat(city.getTile(X, Y)).isEqualTo(RUBBLE);
  }

  @Test
  void dragMoreHorizontallyThanVerticallyConstrainsTheStrokeToARow() {
    Micropolis city = TestTown.flatCity(13);
    ToolStroke stroke = MicropolisTool.ROADS.beginStroke(city, X, Y);

    stroke.dragTo(X + 10, Y + 3);

    assertThat(stroke.getBounds().getHeight()).isEqualTo(1);
  }

  @Test
  void dragMoreVerticallyThanHorizontallyConstrainsTheStrokeToAColumn() {
    Micropolis city = TestTown.flatCity(14);
    ToolStroke stroke = MicropolisTool.ROADS.beginStroke(city, X, Y);

    stroke.dragTo(X + 3, Y + 10);

    assertThat(stroke.getBounds().getWidth()).isEqualTo(1);
  }

  @Test
  void draggingBackwardsCoversTheSameRowAsDraggingForwards() {
    Micropolis city = TestTown.flatCity(15);
    ToolStroke stroke = MicropolisTool.ROADS.beginStroke(city, X, Y);

    stroke.dragTo(X - 10, Y);

    assertThat(stroke.getBounds().getWidth()).isEqualTo(11);
  }

  @Test
  void roadStrokeLeavesNoDirtOnTheDraggedTiles() {
    Micropolis city = TestTown.flatCity(16);
    ToolStroke stroke = MicropolisTool.ROADS.beginStroke(city, X, Y);
    stroke.dragTo(X + 4, Y);

    stroke.apply();

    assertThat(TestTown.countTiles(city, DIRT, DIRT))
        .isEqualTo(city.getWidth() * city.getHeight() - 5);
  }
}
