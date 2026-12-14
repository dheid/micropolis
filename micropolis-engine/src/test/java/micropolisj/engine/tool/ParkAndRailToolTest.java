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

    TestTown.buildOk(city, MicropolisTool.PARK, X, Y);

    assertThat((int) city.getCityMap().getTile(X, Y))
        .isBetween((int) TileConstants.WOODS2, (int) TileConstants.FOUNTAIN);
  }

  @Test
  void parkOnEmptyGroundCostsTenFunds() {
    Micropolis city = TestTown.flatCity(1);
    int fundsBefore = city.getBudget().getTotalFunds();

    TestTown.buildOk(city, MicropolisTool.PARK, X, Y);

    assertThat(city.getBudget().getTotalFunds()).isEqualTo(fundsBefore - 10);
  }

  @Test
  void parkOnRubbleIsAutoBulldozedForOneExtraCoin() {
    Micropolis city = TestTown.flatCity(2);
    city.getCityMap().setTile(X, Y, TileConstants.RUBBLE);
    int fundsBefore = city.getBudget().getTotalFunds();

    TestTown.buildOk(city, MicropolisTool.PARK, X, Y);

    assertThat(city.getBudget().getTotalFunds()).isEqualTo(fundsBefore - 11);
  }

  @Test
  void parkOnABuildingIsRefusedEvenWithAutoBulldoze() {
    Micropolis city = TestTown.flatCity(3);
    TestTown.buildOk(city, MicropolisTool.ROADS, X, Y);

    assertThat(TestTown.build(city, MicropolisTool.PARK, X, Y)).isEqualTo(ToolResult.UH_OH);
  }

  @Test
  void refusedParkLeavesTheBuilding() {
    Micropolis city = TestTown.flatCity(3);
    TestTown.buildOk(city, MicropolisTool.ROADS, X, Y);
    char road = city.getCityMap().getTile(X, Y);

    TestTown.build(city, MicropolisTool.PARK, X, Y);

    assertThat(city.getCityMap().getTile(X, Y)).isEqualTo(road);
  }

  @Test
  void parkIsRefusedWithoutAutoBulldozeWhenGroundIsNotEmpty() {
    Micropolis city = TestTown.flatCity(4);
    city.getSettings().toggleAutoBulldoze();
    city.getCityMap().setTile(X, Y, TileConstants.RUBBLE);

    assertThat(TestTown.build(city, MicropolisTool.PARK, X, Y)).isEqualTo(ToolResult.UH_OH);
  }

  private static Micropolis railJunction() {
    Micropolis city = TestTown.flatCity(5);
    TestTown.buildOk(city, MicropolisTool.RAIL, X, Y - 1);
    TestTown.buildOk(city, MicropolisTool.RAIL, X + 1, Y);
    TestTown.buildOk(city, MicropolisTool.RAIL, X, Y + 1);
    TestTown.buildOk(city, MicropolisTool.RAIL, X - 1, Y);
    TestTown.buildOk(city, MicropolisTool.RAIL, X, Y);
    return city;
  }

  @Test
  void railIsLaidAtTheJunction() {
    assertThat((int) railJunction().getCityMap().getTile(X, Y)).isNotEqualTo(TileConstants.DIRT);
  }

  @Test
  void railNextToTheJunctionStays() {
    assertThat(railJunction().getCityMap().getTile(X, Y - 1)).isNotEqualTo(TileConstants.DIRT);
  }
}
