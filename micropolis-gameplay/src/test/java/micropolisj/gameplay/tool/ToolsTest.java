package micropolisj.gameplay.tool;

import static micropolisj.foundation.map.TileConstants.DIRT;
import static micropolisj.foundation.map.TileConstants.RIVER;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.City;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class ToolsTest {

  private static final String BUILDING_TOOLS =
      "RESIDENTIAL|COMMERCIAL|INDUSTRIAL|FIRE|POLICE|STADIUM|SEAPORT|POWERPLANT|NUCLEAR|AIRPORT"
          + "|PARK|WIRE|ROADS|RAIL";

  private static City emptyLandFor(MicropolisTool tool) {
    City city = TownFixture.flatCity(1);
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
    City city = emptyLandFor(tool);

    assertThat(TownFixture.build(city, tool, 30, 30)).isEqualTo(ToolResult.SUCCESS);
  }

  @ParameterizedTest
  @EnumSource(mode = EnumSource.Mode.MATCH_ANY, names = BUILDING_TOOLS)
  void toolChargesMoney(MicropolisTool tool) {
    City city = emptyLandFor(tool);
    int funds = city.getBudget().getTotalFunds();

    TownFixture.build(city, tool, 30, 30);

    assertThat(city.getBudget().getTotalFunds()).isLessThan(funds);
  }

  @ParameterizedTest
  @EnumSource(mode = EnumSource.Mode.MATCH_ANY, names = BUILDING_TOOLS)
  void toolChangesThePointedTile(MicropolisTool tool) {
    City city = emptyLandFor(tool);

    TownFixture.build(city, tool, 30, 30);

    assertThat(city.getCityMap().getTile(30, 30)).isNotEqualTo(DIRT);
  }

  @Test
  void toolFailsWithInsufficientFunds() {
    City city = TownFixture.flatCity(1);
    city.getBudget().setTotalFunds(10);

    ToolResult result = TownFixture.build(city, MicropolisTool.AIRPORT, 30, 30);

    assertThat(result).isEqualTo(ToolResult.INSUFFICIENT_FUNDS);
  }

  @Test
  void unaffordableBuildingIsNotBuilt() {
    City city = TownFixture.flatCity(1);
    city.getBudget().setTotalFunds(10);

    TownFixture.build(city, MicropolisTool.AIRPORT, 30, 30);

    assertThat(city.getCityMap().getTile(30, 30)).isEqualTo(DIRT);
  }

  @Test
  void unaffordableBuildingCostsNothing() {
    City city = TownFixture.flatCity(1);
    city.getBudget().setTotalFunds(10);

    TownFixture.build(city, MicropolisTool.AIRPORT, 30, 30);

    assertThat(city.getBudget().getTotalFunds()).isEqualTo(10);
  }

  @Test
  void toolFailsOutsideOfMap() {
    City city = TownFixture.flatCity(1);

    assertThat(TownFixture.build(city, MicropolisTool.RESIDENTIAL, 0, 0))
        .isEqualTo(ToolResult.UH_OH);
  }

  @Test
  void zoneCannotBeBuiltOverAnotherZone() {
    City city = TownFixture.flatCity(1);
    TownFixture.buildOk(city, MicropolisTool.RESIDENTIAL, 30, 30);

    ToolResult result = TownFixture.build(city, MicropolisTool.COMMERCIAL, 30, 30);

    assertThat(result).isNotEqualTo(ToolResult.SUCCESS);
  }

  @Test
  void refusedZoneCostsNothing() {
    City city = TownFixture.flatCity(1);
    TownFixture.buildOk(city, MicropolisTool.RESIDENTIAL, 30, 30);
    int funds = city.getBudget().getTotalFunds();

    TownFixture.build(city, MicropolisTool.COMMERCIAL, 30, 30);

    assertThat(city.getBudget().getTotalFunds()).isEqualTo(funds);
  }
}
