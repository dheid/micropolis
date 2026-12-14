package micropolisj.engine.tool;

import static micropolisj.engine.map.TileConstants.DIRT;
import static micropolisj.engine.map.TileConstants.RIVER;
import static micropolisj.engine.map.TileConstants.ROADS;
import static micropolisj.engine.map.TileConstants.RUBBLE;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.engine.Micropolis;
import micropolisj.engine.TestTown;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Characterization tests: a dragged stroke charges the sum of its parts, and only for the tiles it
 * actually builds or clears. The unit costs are those of the original game.
 */
class StrokeCostTest {

  private static final int FROM_X = 20;
  private static final int TO_X = 30;
  private static final int Y = 30;
  private static final int TILES_IN_STROKE = TO_X - FROM_X + 1;

  private static final int ROAD_COST = 10;
  private static final int BULLDOZE_COST = 1;
  private static final int RICH_TOWN_FUNDS = 1_000_000;

  private static final int WATER_FROM_X = 20;
  private static final int WATER_TO_X = 29;
  private static final int STROKE_FROM_X = 15;
  private static final int STROKE_TO_X = 35;
  private static final int LAND_TILES_AROUND_WATER =
      (WATER_FROM_X - STROKE_FROM_X) + (STROKE_TO_X - WATER_TO_X);
  private static final int WATER_TILES = WATER_TO_X - WATER_FROM_X + 1;

  private static Micropolis richFlatCity() {
    Micropolis city = TestTown.flatCity(1);
    city.getBudget().setTotalFunds(RICH_TOWN_FUNDS);
    return city;
  }

  private static int fundsSpentByStroke(Micropolis city, MicropolisTool tool, int fromX, int toX) {
    int before = city.getBudget().getTotalFunds();
    ToolStroke stroke = tool.beginStroke(city.getToolTarget(), fromX, Y);
    stroke.dragTo(toX, Y);
    stroke.apply();
    return before - city.getBudget().getTotalFunds();
  }

  @ParameterizedTest(name = "{0} over dirt costs {1} per tile")
  @CsvSource({"ROADS,10", "RAIL,20", "WIRE,5"})
  void strokeOverDirtChargesUnitCostPerTile(MicropolisTool tool, int unitCost) {
    Micropolis city = richFlatCity();

    int spent = fundsSpentByStroke(city, tool, FROM_X, TO_X);

    assertThat(spent).isEqualTo(TILES_IN_STROKE * unitCost);
  }

  @Test
  void roadStrokeOverExistingRoadChargesOnlyForNewTiles() {
    Micropolis city = richFlatCity();
    for (int x = FROM_X; x < FROM_X + 5; x++) {
      city.getCityMap().setTile(x, Y, ROADS);
    }

    int spent = fundsSpentByStroke(city, MicropolisTool.ROADS, FROM_X, TO_X);

    assertThat(spent).isEqualTo((TILES_IN_STROKE - 5) * ROAD_COST);
  }

  @ParameterizedTest(name = "{0} across water costs {1} on land and {2} per water tile")
  @CsvSource({"ROADS,10,50", "WIRE,5,25", "RAIL,20,100"})
  void strokeAcrossWaterChargesWaterCostForEachWaterTile(
      MicropolisTool tool, int landCost, int waterCost) {
    Micropolis city = richFlatCity();
    for (int x = WATER_FROM_X; x <= WATER_TO_X; x++) {
      city.getCityMap().setTile(x, Y, RIVER);
    }

    int spent = fundsSpentByStroke(city, tool, STROKE_FROM_X, STROKE_TO_X);

    assertThat(spent).isEqualTo(LAND_TILES_AROUND_WATER * landCost + WATER_TILES * waterCost);
  }

  @Test
  void previewCostIsTheFundsThatApplyCharges() {
    Micropolis city = richFlatCity();
    ToolStroke stroke = MicropolisTool.ROADS.beginStroke(city.getToolTarget(), FROM_X, Y);
    stroke.dragTo(TO_X, Y);
    int previewCost = stroke.getPreview().getCost();
    int before = city.getBudget().getTotalFunds();

    stroke.apply();

    assertThat(before - city.getBudget().getTotalFunds()).isEqualTo(previewCost);
  }

  @Test
  void unaffordableRoadStrokeIsRejectedAsAWhole() {
    Micropolis city = TestTown.flatCity(1);
    city.getBudget().setTotalFunds(ROAD_COST * TILES_IN_STROKE - 1);
    ToolStroke stroke = MicropolisTool.ROADS.beginStroke(city.getToolTarget(), FROM_X, Y);
    stroke.dragTo(TO_X, Y);

    assertThat(stroke.apply()).isEqualTo(ToolResult.INSUFFICIENT_FUNDS);
  }

  @Test
  void unaffordableRoadStrokeChargesNothing() {
    Micropolis city = TestTown.flatCity(1);
    int funds = ROAD_COST * TILES_IN_STROKE - 1;
    city.getBudget().setTotalFunds(funds);
    ToolStroke stroke = MicropolisTool.ROADS.beginStroke(city.getToolTarget(), FROM_X, Y);
    stroke.dragTo(TO_X, Y);

    stroke.apply();

    assertThat(city.getBudget().getTotalFunds()).isEqualTo(funds);
  }

  @Test
  void unaffordableRoadStrokeLeavesTheDraggedTilesUnbuilt() {
    Micropolis city = TestTown.flatCity(1);
    city.getBudget().setTotalFunds(ROAD_COST * TILES_IN_STROKE - 1);
    ToolStroke stroke = MicropolisTool.ROADS.beginStroke(city.getToolTarget(), FROM_X, Y);
    stroke.dragTo(TO_X, Y);

    stroke.apply();

    assertThat(city.getCityMap().getTile(FROM_X, Y)).isEqualTo(DIRT);
  }

  @Test
  void bulldozingAStrokeChargesOneFundPerClearedTile() {
    Micropolis city = richFlatCity();
    for (int x = FROM_X; x < FROM_X + 5; x++) {
      city.getCityMap().setTile(x, Y, RUBBLE);
    }

    int spent = fundsSpentByStroke(city, MicropolisTool.BULLDOZER, FROM_X, FROM_X + 4);

    assertThat(spent).isEqualTo(5 * BULLDOZE_COST);
  }
}
