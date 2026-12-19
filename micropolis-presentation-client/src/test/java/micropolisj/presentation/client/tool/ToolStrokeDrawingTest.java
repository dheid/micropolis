package micropolisj.presentation.client.tool;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.chalk.ChalkBoard;
import micropolisj.presentation.client.chalk.ChalkPen;
import org.junit.jupiter.api.Test;

class ToolStrokeDrawingTest {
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
  void aStrokeIsDrawingUntilItIsFinished() {
    tools.setTool(MicropolisTool.ROADS);
    tools.beginAt(X, Y);

    assertThat(tools.isDrawing()).isTrue();
  }

  @Test
  void drawingOnShowsTheLongerPreview() {
    tools.setTool(MicropolisTool.ROADS);
    tools.beginAt(X, Y);
    tools.drawTo(X + 3, Y);

    assertThat(view.getCursors().get(view.getCursors().size() - 1).getWidth()).isEqualTo(4);
  }

  @Test
  void drawingOnBuildsTheWholeStroke() {
    tools.setTool(MicropolisTool.ROADS);
    tools.beginAt(X, Y);
    tools.drawTo(X + 3, Y);
    tools.finishDrawing();

    assertThat(fixture.getFeedback().getEvents()).contains(RecordingToolFeedback.BUILT_EVENT);
  }

  @Test
  void nothingBeginsWithoutATool() {
    tools.beginAt(X, Y);

    assertThat(tools.isDrawing()).isFalse();
  }
}
