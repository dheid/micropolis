package micropolisj.engine.tool;

import static micropolisj.engine.map.TileConstants.DIRT;
import static micropolisj.engine.map.TileConstants.RIVER;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.engine.Micropolis;
import micropolisj.engine.TestTown;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class ToolsTest {

  private static final String BUILDING_TOOLS =
      "RESIDENTIAL|COMMERCIAL|INDUSTRIAL|FIRE|POLICE|STADIUM|SEAPORT|POWERPLANT|NUCLEAR|AIRPORT"
          + "|PARK|WIRE|ROADS|RAIL";

  private static Micropolis emptyLandFor(MicropolisTool tool) {
    Micropolis city = TestTown.flatCity(1);
    // seaports must touch water
    if (tool == MicropolisTool.SEAPORT) {
      for (int y = 0; y < city.getCityMap().getHeight(); y++) {
        city.getCityMap().setTile(36, y, RIVER);
        city.getCityMap().setTile(37, y, RIVER);
      }
    }
    return city;
  }

  @ParameterizedTest
  @EnumSource(mode = EnumSource.Mode.MATCH_ANY, names = BUILDING_TOOLS)
  void toolBuildsOnEmptyLand(MicropolisTool tool) {
    Micropolis city = emptyLandFor(tool);

    assertThat(TestTown.build(city, tool, 30, 30)).isEqualTo(ToolResult.SUCCESS);
  }

  @ParameterizedTest
  @EnumSource(mode = EnumSource.Mode.MATCH_ANY, names = BUILDING_TOOLS)
  void toolChargesMoney(MicropolisTool tool) {
    Micropolis city = emptyLandFor(tool);
    int funds = city.getBudget().getTotalFunds();

    TestTown.build(city, tool, 30, 30);

    assertThat(city.getBudget().getTotalFunds()).isLessThan(funds);
  }

  @ParameterizedTest
  @EnumSource(mode = EnumSource.Mode.MATCH_ANY, names = BUILDING_TOOLS)
  void toolChangesThePointedTile(MicropolisTool tool) {
    Micropolis city = emptyLandFor(tool);

    TestTown.build(city, tool, 30, 30);

    assertThat(city.getCityMap().getTile(30, 30)).isNotEqualTo(DIRT);
  }

  @Test
  void toolFailsWithInsufficientFunds() {
    Micropolis city = TestTown.flatCity(1);
    city.getBudget().setTotalFunds(10);

    ToolResult result = TestTown.build(city, MicropolisTool.AIRPORT, 30, 30);

    assertThat(result).isEqualTo(ToolResult.INSUFFICIENT_FUNDS);
  }

  @Test
  void unaffordableBuildingIsNotBuilt() {
    Micropolis city = TestTown.flatCity(1);
    city.getBudget().setTotalFunds(10);

    TestTown.build(city, MicropolisTool.AIRPORT, 30, 30);

    assertThat(city.getCityMap().getTile(30, 30)).isEqualTo(DIRT);
  }

  @Test
  void unaffordableBuildingCostsNothing() {
    Micropolis city = TestTown.flatCity(1);
    city.getBudget().setTotalFunds(10);

    TestTown.build(city, MicropolisTool.AIRPORT, 30, 30);

    assertThat(city.getBudget().getTotalFunds()).isEqualTo(10);
  }

  @Test
  void toolFailsOutsideOfMap() {
    Micropolis city = TestTown.flatCity(1);

    assertThat(TestTown.build(city, MicropolisTool.RESIDENTIAL, 0, 0)).isEqualTo(ToolResult.UH_OH);
  }

  @Test
  void zoneCannotBeBuiltOverAnotherZone() {
    Micropolis city = TestTown.flatCity(1);
    TestTown.buildOk(city, MicropolisTool.RESIDENTIAL, 30, 30);

    ToolResult result = TestTown.build(city, MicropolisTool.COMMERCIAL, 30, 30);

    assertThat(result).isNotEqualTo(ToolResult.SUCCESS);
  }

  @Test
  void refusedZoneCostsNothing() {
    Micropolis city = TestTown.flatCity(1);
    TestTown.buildOk(city, MicropolisTool.RESIDENTIAL, 30, 30);
    int funds = city.getBudget().getTotalFunds();

    TestTown.build(city, MicropolisTool.COMMERCIAL, 30, 30);

    assertThat(city.getBudget().getTotalFunds()).isEqualTo(funds);
  }
}
