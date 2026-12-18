package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.map.PointerButton;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** The player sees where a tool cannot build and is told why it did not. */
class PlacementFeedbackTest {
  private final ToolFixture fixture = new ToolFixture();

  private void clickOn(MicropolisTool tool, char tile) {
    fixture.flatLand();
    fixture.getCity().getCityMap().setTile(10, 10, tile);
    fixture.getTools().setTool(tool);
    fixture.click(PointerButton.PRIMARY);
  }

  @ParameterizedTest(name = "{0} over water")
  @CsvSource({"RESIDENTIAL", "ROADS", "RAIL", "WIRE", "PARK", "POWERPLANT"})
  void everyToolSaysThatItCannotBuildOnWater(MicropolisTool tool) {
    clickOn(tool, TileConstants.RIVER);

    assertThat(fixture.getFeedback().getEvents()).containsExactly("CANNOT_BUILD_ON_WATER", "UHUH");
  }

  @ParameterizedTest(name = "tile {0} gives {1}")
  @CsvSource({
    "30, TREES_IN_THE_WAY",
    "45, RUBBLE_IN_THE_WAY",
    "66, BULLDOZE_FIRST",
    "244, BUILDING_IN_THE_WAY"
  })
  void namesWhatIsInTheWay(int tile, String message) {
    fixture.getCity().getSettings().toggleAutoBulldoze();

    clickOn(MicropolisTool.RESIDENTIAL, (char) tile);

    assertThat(fixture.getFeedback().getEvents()).containsExactly(message, "UHUH");
  }

  @Test
  void saysThatTheCityEndsThere() {
    fixture.flatLand();
    fixture.getTools().setTool(MicropolisTool.RESIDENTIAL);

    fixture.getTools().beginAt(0, 0);
    fixture.getTools().finishDrawing();

    assertThat(fixture.getFeedback().getEvents()).containsExactly("BEYOND_CITY_EDGE", "UHUH");
  }

  @Test
  void staysSilentWhereTheRoadAlreadyRuns() {
    clickOn(MicropolisTool.ROADS, TileConstants.ROADS);

    assertThat(fixture.getFeedback().getEvents()).isEmpty();
  }

  @Test
  void crossesOutABlockedTileBeforeTheClick() {
    fixture.flatLand();
    fixture.getCity().getCityMap().setTile(10, 10, TileConstants.RIVER);
    fixture.getTools().setTool(MicropolisTool.POWERPLANT);

    fixture.getTools().showAt(10, 10);

    assertThat(fixture.crossesOut(10, 10)).isTrue();
  }

  @Test
  void crossesOutNothingWhereTheBuildingFits() {
    fixture.flatLand();
    fixture.getTools().setTool(MicropolisTool.POWERPLANT);

    fixture.getTools().showAt(10, 10);

    assertThat(fixture.crossesOut(10, 10)).isFalse();
  }

  @Test
  void crossesOutBlockedTilesOfADraggedLine() {
    fixture.flatLand();
    fixture.getCity().getCityMap().setTile(12, 10, TileConstants.ROADS);
    fixture.getTools().setTool(MicropolisTool.PARK);

    fixture.getTools().beginAt(10, 10);
    fixture.getTools().drawTo(12, 10);

    assertThat(fixture.crossesOut(12, 10)).isTrue();
  }
}
