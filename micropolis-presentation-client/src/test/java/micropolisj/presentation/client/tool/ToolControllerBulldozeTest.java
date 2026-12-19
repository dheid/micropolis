package micropolisj.presentation.client.tool;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.chalk.ChalkBoard;
import micropolisj.presentation.client.chalk.ChalkPen;
import org.junit.jupiter.api.Test;

class ToolControllerBulldozeTest {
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
  void bulldozesWithAnyToolWhileAskedTo() {
    tools.setTool(MicropolisTool.ROADS);
    tools.setBulldozing(true);
    tools.beginAt(X, Y);

    assertThat(view.getCursorTools()).last().isEqualTo(MicropolisTool.BULLDOZER);
  }

  @Test
  void buildsWithTheSelectedToolWithoutBeingAsked() {
    tools.setTool(MicropolisTool.ROADS);
    tools.beginAt(X, Y);

    assertThat(view.getCursorTools()).last().isEqualTo(MicropolisTool.ROADS);
  }

  @Test
  void keepsTheSelectedToolAfterBulldozing() {
    tools.setTool(MicropolisTool.ROADS);
    tools.setBulldozing(true);
    tools.beginAt(X, Y);
    tools.finishDrawing();

    assertThat(view.getCursorTools()).last().isEqualTo(MicropolisTool.ROADS);
  }

  @Test
  void bulldozesTheWholeStrokeEvenIfTheKeyIsReleasedEarly() {
    tools.setTool(MicropolisTool.ROADS);
    tools.setBulldozing(true);
    tools.beginAt(X, Y);
    tools.setBulldozing(false);
    tools.drawTo(X + 1, Y);

    assertThat(view.getCursorTools()).last().isEqualTo(MicropolisTool.BULLDOZER);
  }
}
