package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** The player sees where a tool cannot build and is told why it did not. */
class PlacementFeedbackTest {
  private static final int TILE = 16;
  private static final int WHITE = 0xffffffff;

  private final ToolFixture fixture = new ToolFixture();

  private void clickOn(MicropolisTool tool, char tile) {
    fixture.flatLand();
    fixture.getCity().getCityMap().setTile(10, 10, tile);
    fixture.getTools().setTool(tool);
    fixture.click(MouseEvent.BUTTON1);
  }

  private int centerOfTile(int x, int y) {
    int width = (x + 2) * TILE;
    int height = (y + 2) * TILE;
    BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
    fixture.getMap().setSize(fixture.getMap().getPreferredSize());
    Graphics2D graphics = image.createGraphics();
    graphics.setClip(0, 0, width, height);
    fixture.getMap().paint(graphics);
    graphics.dispose();
    return image.getRGB(x * TILE + TILE / 2 - 1, y * TILE + TILE / 2 - 1);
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

    assertThat(centerOfTile(10, 10)).isEqualTo(WHITE);
  }

  @Test
  void crossesOutNothingWhereTheBuildingFits() {
    fixture.flatLand();
    fixture.getTools().setTool(MicropolisTool.POWERPLANT);

    fixture.getTools().showAt(10, 10);

    assertThat(centerOfTile(10, 10)).isNotEqualTo(WHITE);
  }

  @Test
  void crossesOutBlockedTilesOfADraggedLine() {
    fixture.flatLand();
    fixture.getCity().getCityMap().setTile(12, 10, TileConstants.ROADS);
    fixture.getTools().setTool(MicropolisTool.PARK);

    fixture.getTools().beginAt(10, 10);
    fixture.getTools().drawTo(12, 10);

    assertThat(centerOfTile(12, 10)).isEqualTo(WHITE);
  }
}
