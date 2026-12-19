package micropolisj.presentation.client.tool;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.CityRect;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.chalk.ChalkBoard;
import micropolisj.presentation.client.chalk.ChalkPen;
import org.junit.jupiter.api.Test;

class ToolMapViewTest {
  private static final int X = 10;
  private static final int Y = 12;

  private final ToolOutcomeFixture fixture = new ToolOutcomeFixture();
  private final RecordingToolMapView view = new RecordingToolMapView();
  private final ToolController tools =
      new ToolController(
          view,
          fixture.getCity()::getToolTarget,
          fixture.getOutcome(),
          new ChalkPen(new ChalkBoard()));

  @Test
  void cancellingRemovesCursorAndPreview() {
    tools.setTool(MicropolisTool.ROADS);
    tools.beginAt(X, Y);
    view.getEvents().clear();
    tools.cancelStroke();

    assertThat(view.getEvents()).containsExactly("preview hidden", "cursor hidden");
  }

  @Test
  void aStrokeShowsItsPreview() {
    tools.setTool(MicropolisTool.ROADS);
    tools.beginAt(X, Y);

    assertThat(view.getEvents()).containsExactly("cursor", "preview");
  }

  @Test
  void aFinishedStrokeHidesItsPreview() {
    tools.setTool(MicropolisTool.ROADS);
    tools.beginAt(X, Y);
    tools.finishDrawing();

    assertThat(view.getEvents()).contains("preview hidden");
  }

  @Test
  void theCursorOfTheKeysCoversOneTileWithoutATool() {
    tools.showAt(X, Y);

    assertThat(view.getCursors()).containsExactly(new CityRect(X, Y, 1, 1));
  }

  @Test
  void theCursorOfTheKeysNamesNoToolWithoutOne() {
    tools.showAt(X, Y);

    assertThat(view.getCursorTools()).containsExactly((MicropolisTool) null);
  }

  @Test
  void theCursorNamesTheSelectedTool() {
    tools.setTool(MicropolisTool.PARK);
    tools.showAt(X, Y);

    assertThat(view.getCursorTools()).containsExactly(MicropolisTool.PARK);
  }
}
