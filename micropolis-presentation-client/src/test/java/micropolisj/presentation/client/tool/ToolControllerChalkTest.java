package micropolisj.presentation.client.tool;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.chalk.ChalkBoard;
import micropolisj.presentation.client.chalk.ChalkLine;
import micropolisj.presentation.client.chalk.ChalkPen;
import micropolisj.presentation.client.chalk.ChalkPoint;
import org.junit.jupiter.api.Test;

class ToolControllerChalkTest {
  private static final int X = 10;
  private static final int Y = 12;

  private final ToolOutcomeFixture fixture = new ToolOutcomeFixture();
  private final ChalkBoard board = new ChalkBoard();
  private final ToolController tools =
      new ToolController(
          new RecordingToolMapView(),
          fixture.getCity()::getToolTarget,
          fixture.getOutcome(),
          new ChalkPen(board));

  private void drawWithTheKeys() {
    tools.setTool(MicropolisTool.CHALK);
    tools.beginAt(X, Y);
    tools.drawTo(X + 1, Y);
  }

  @Test
  void drawsFromTileMiddleToTileMiddleWithTheKeys() {
    drawWithTheKeys();

    assertThat(board.lines())
        .containsExactly(
            new ChalkLine(List.of(ChalkPoint.centreOf(X, Y), ChalkPoint.centreOf(X + 1, Y))));
  }

  @Test
  void isDrawingUntilTheChalkIsLifted() {
    drawWithTheKeys();

    assertThat(tools.isDrawing()).isTrue();
  }

  @Test
  void liftsTheChalkWhenTheStrokeIsFinished() {
    drawWithTheKeys();

    tools.finishDrawing();

    assertThat(tools.isDrawing()).isFalse();
  }

  @Test
  void buildsNothingWithTheChalk() {
    drawWithTheKeys();

    tools.finishDrawing();

    assertThat(fixture.getFeedback().getEvents()).isEmpty();
  }

  @Test
  void throwsAwayACancelledLine() {
    drawWithTheKeys();

    tools.cancelStroke();

    assertThat(board.lines()).isEmpty();
  }

  @Test
  void runsWaitingWorkAfterTheChalkIsLifted() {
    drawWithTheKeys();
    int[] runs = {0};
    tools.whenIdle(() -> runs[0]++);

    tools.finishDrawing();

    assertThat(runs[0]).isEqualTo(1);
  }
}
