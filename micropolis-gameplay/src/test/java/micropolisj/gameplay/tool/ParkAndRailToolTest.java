package micropolisj.gameplay.tool;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.City;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.api.Test;

class ParkAndRailToolTest {

  private static final int X = 50;
  private static final int Y = 50;

  @Test
  void parkOnEmptyGroundPlantsTreesOrAFountain() {
    City city = TownFixture.flatCity(1);

    TownFixture.buildOk(city, MicropolisTool.PARK, X, Y);

    assertThat((int) city.getCityMap().getTile(X, Y))
        .isBetween((int) TileConstants.WOODS2, (int) TileConstants.FOUNTAIN);
  }

  @Test
  void parkOnEmptyGroundCostsTenFunds() {
    City city = TownFixture.flatCity(1);
    int fundsBefore = city.getBudget().getTotalFunds();

    TownFixture.buildOk(city, MicropolisTool.PARK, X, Y);

    assertThat(city.getBudget().getTotalFunds()).isEqualTo(fundsBefore - 10);
  }

  @Test
  void parkOnRubbleIsAutoBulldozedForOneExtraCoin() {
    City city = TownFixture.flatCity(2);
    city.getCityMap().setTile(X, Y, TileConstants.RUBBLE);
    int fundsBefore = city.getBudget().getTotalFunds();

    TownFixture.buildOk(city, MicropolisTool.PARK, X, Y);

    assertThat(city.getBudget().getTotalFunds()).isEqualTo(fundsBefore - 11);
  }

  @Test
  void parkOnABuildingIsRefusedEvenWithAutoBulldoze() {
    City city = TownFixture.flatCity(3);
    TownFixture.buildOk(city, MicropolisTool.ROADS, X, Y);

    assertThat(TownFixture.build(city, MicropolisTool.PARK, X, Y)).isEqualTo(ToolResult.UH_OH);
  }

  @Test
  void refusedParkLeavesTheBuilding() {
    City city = TownFixture.flatCity(3);
    TownFixture.buildOk(city, MicropolisTool.ROADS, X, Y);
    char road = city.getCityMap().getTile(X, Y);

    TownFixture.build(city, MicropolisTool.PARK, X, Y);

    assertThat(city.getCityMap().getTile(X, Y)).isEqualTo(road);
  }

  @Test
  void parkIsRefusedWithoutAutoBulldozeWhenGroundIsNotEmpty() {
    City city = TownFixture.flatCity(4);
    city.getSettings().toggleAutoBulldoze();
    city.getCityMap().setTile(X, Y, TileConstants.RUBBLE);

    assertThat(TownFixture.build(city, MicropolisTool.PARK, X, Y)).isEqualTo(ToolResult.UH_OH);
  }

  private static City railJunction() {
    City city = TownFixture.flatCity(5);
    TownFixture.buildOk(city, MicropolisTool.RAIL, X, Y - 1);
    TownFixture.buildOk(city, MicropolisTool.RAIL, X + 1, Y);
    TownFixture.buildOk(city, MicropolisTool.RAIL, X, Y + 1);
    TownFixture.buildOk(city, MicropolisTool.RAIL, X - 1, Y);
    TownFixture.buildOk(city, MicropolisTool.RAIL, X, Y);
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
