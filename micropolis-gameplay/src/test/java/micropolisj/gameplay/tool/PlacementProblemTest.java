package micropolisj.gameplay.tool;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;

import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.City;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

/** A tool tells which tiles keep it from building, and why. */
class PlacementProblemTest {

  private static final int X = 50;
  private static final int Y = 50;

  private static City cityWith(int tile) {
    City city = TownFixture.flatCity(1);
    city.getCityMap().setTile(X, Y, (char) tile);
    return city;
  }

  private static ToolPreview plan(City city, MicropolisTool tool, int x, int y) {
    return tool.beginStroke(city.getToolTarget(), x, y).getPreview();
  }

  @ParameterizedTest(name = "tile {0} under a zone is {1}")
  @CsvSource({
    "2, WATER",
    "3, WATER",
    "4, WATER",
    "66, OBSTACLE",
  })
  void namesWhatIsInTheWayOfAZone(int tile, PlacementProblem problem) {
    City city = cityWith(tile);

    assertThat(plan(city, MicropolisTool.RESIDENTIAL, X, Y).getBlocked())
        .containsExactly(entry(new CityLocation(X, Y), problem));
  }

  @ParameterizedTest(name = "tile {0} is {1} where clearing is off")
  @CsvSource({"30, TREES", "45, RUBBLE"})
  void namesTreesAndRubbleWithoutAutoBulldoze(int tile, PlacementProblem problem) {
    City city = cityWith(tile);
    city.getSettings().toggleAutoBulldoze();

    assertThat(plan(city, MicropolisTool.RESIDENTIAL, X, Y).getProblem()).contains(problem);
  }

  @Test
  void namesABuildingInTheWay() {
    City city = TownFixture.flatCity(1);
    TownFixture.buildOk(city, MicropolisTool.RESIDENTIAL, X, Y);

    assertThat(plan(city, MicropolisTool.POWERPLANT, X, Y).getProblem())
        .contains(PlacementProblem.BUILDING);
  }

  @Test
  void blocksNothingOnClearGround() {
    City city = TownFixture.flatCity(1);

    assertThat(plan(city, MicropolisTool.AIRPORT, X, Y).getBlocked()).isEmpty();
  }

  @ParameterizedTest
  @EnumSource(
      value = MicropolisTool.class,
      names = {"ROADS", "RAIL", "WIRE", "PARK"})
  void blocksWaterForEveryOneTileTool(MicropolisTool tool) {
    City city = cityWith(TileConstants.RIVER);

    assertThat(plan(city, tool, X, Y).getProblem()).contains(PlacementProblem.WATER);
  }

  @ParameterizedTest
  @EnumSource(
      value = MicropolisTool.class,
      names = {"ROADS", "RAIL", "WIRE"})
  void blocksNothingWhereTheLineAlreadyRuns(MicropolisTool tool) {
    City city = TownFixture.flatCity(1);
    TownFixture.buildOk(city, tool, X, Y);

    assertThat(plan(city, tool, X, Y).getBlocked()).isEmpty();
  }

  @Test
  void tellsOfWaterBeforeWhatTheBulldozerClears() {
    City city = cityWith(TileConstants.ROADS);
    city.getCityMap().setTile(X + 1, Y, TileConstants.RIVER);

    assertThat(plan(city, MicropolisTool.RESIDENTIAL, X, Y).getProblem())
        .contains(PlacementProblem.WATER);
  }
}
