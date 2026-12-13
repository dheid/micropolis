package micropolisj.engine.tool;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.engine.Micropolis;
import micropolisj.engine.TestTown;
import micropolisj.engine.map.TileConstants;
import org.junit.jupiter.api.Test;

class ParkAndRailToolTest {

  private static final int X = 50;
  private static final int Y = 50;

  @Test
  void parkOnEmptyGroundPlantsTreesOrAFountain() {
    Micropolis city = TestTown.flatCity(1);
    int fundsBefore = city.getBudget().getTotalFunds();

    TestTown.buildOk(city, MicropolisTool.PARK, X, Y);

    assertThat((int) city.getTile(X, Y))
        .isBetween((int) TileConstants.WOODS2, (int) TileConstants.FOUNTAIN);
    assertThat(city.getBudget().getTotalFunds()).isEqualTo(fundsBefore - 10);
  }

  @Test
  void parkOnRubbleIsAutoBulldozedForOneExtraCoin() {
    Micropolis city = TestTown.flatCity(2);
    city.setTile(X, Y, TileConstants.RUBBLE);
    int fundsBefore = city.getBudget().getTotalFunds();

    TestTown.buildOk(city, MicropolisTool.PARK, X, Y);

    assertThat(city.getBudget().getTotalFunds()).isEqualTo(fundsBefore - 11);
  }

  @Test
  void parkOnABuildingIsRefusedEvenWithAutoBulldoze() {
    Micropolis city = TestTown.flatCity(3);
    TestTown.buildOk(city, MicropolisTool.ROADS, X, Y);
    char road = city.getTile(X, Y);

    assertThat(TestTown.build(city, MicropolisTool.PARK, X, Y)).isEqualTo(ToolResult.UH_OH);
    assertThat(city.getTile(X, Y)).isEqualTo(road);
  }

  @Test
  void parkIsRefusedWithoutAutoBulldozeWhenGroundIsNotEmpty() {
    Micropolis city = TestTown.flatCity(4);
    city.getSettings().toggleAutoBulldoze();
    city.setTile(X, Y, TileConstants.RUBBLE);

    assertThat(TestTown.build(city, MicropolisTool.PARK, X, Y)).isEqualTo(ToolResult.UH_OH);
  }

  @Test
  void railsAroundAJunctionConnectToIt() {
    Micropolis city = TestTown.flatCity(5);
    TestTown.buildOk(city, MicropolisTool.RAIL, X, Y - 1);
    TestTown.buildOk(city, MicropolisTool.RAIL, X + 1, Y);
    TestTown.buildOk(city, MicropolisTool.RAIL, X, Y + 1);
    TestTown.buildOk(city, MicropolisTool.RAIL, X - 1, Y);

    TestTown.buildOk(city, MicropolisTool.RAIL, X, Y);

    assertThat((int) city.getTile(X, Y)).isNotEqualTo(TileConstants.DIRT);
    assertThat(city.getTile(X, Y - 1)).isNotEqualTo(TileConstants.DIRT);
  }

  @Test
  void strokeEndpointsCanBeMoved() {
    Micropolis city = TestTown.flatCity(6);
    ToolStroke stroke = MicropolisTool.ROADS.beginStroke(city, 10, 10);

    stroke.setXpos(11);
    stroke.setYpos(12);
    stroke.setXdest(13);
    stroke.setYdest(14);

    assertThat(stroke.getXpos()).isEqualTo(11);
    assertThat(stroke.getYpos()).isEqualTo(12);
    assertThat(stroke.getXdest()).isEqualTo(13);
    assertThat(stroke.getYdest()).isEqualTo(14);
    assertThat(stroke.getCity()).isSameAs(city);
    assertThat(stroke.getTool()).isEqualTo(MicropolisTool.ROADS);
  }
}
