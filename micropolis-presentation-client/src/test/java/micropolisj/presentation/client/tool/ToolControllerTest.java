package micropolisj.presentation.client.tool;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.chalk.ChalkBoard;
import micropolisj.presentation.client.chalk.ChalkPen;
import org.junit.jupiter.api.Test;

class ToolControllerTest {
  private static final String LATER = "later";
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
  void aCancelledStrokeBuildsNothing() {
    tools.setTool(MicropolisTool.ROADS);
    tools.beginAt(X, Y);
    tools.cancelStroke();
    tools.finishDrawing();

    assertThat(fixture.getFeedback().getEvents()).isEmpty();
  }

  @Test
  void thereIsNothingToCancelWithoutAStroke() {
    assertThat(tools.cancelStroke()).isFalse();
  }

  @Test
  void postponesWorkUntilTheStrokeIsFinished() {
    tools.setTool(MicropolisTool.ROADS);
    tools.beginAt(X, Y);
    tools.whenIdle(() -> fixture.getFeedback().getEvents().add(LATER));

    assertThat(fixture.getFeedback().getEvents()).isEmpty();
  }

  @Test
  void runsPostponedWorkAfterTheStroke() {
    tools.setTool(MicropolisTool.ROADS);
    tools.beginAt(X, Y);
    tools.whenIdle(() -> fixture.getFeedback().getEvents().add(LATER));
    tools.finishDrawing();

    assertThat(fixture.getFeedback().getEvents()).endsWith(LATER);
  }

  @Test
  void draggingTheQueryToolQueriesEveryNewTile() {
    tools.setTool(MicropolisTool.QUERY);
    tools.beginAt(X, Y);
    tools.drawTo(X + 1, Y);

    assertThat(fixture.getFeedback().getEvents())
        .containsExactly(RecordingToolFeedback.QUERY, RecordingToolFeedback.QUERY);
  }

  @Test
  void restingOnATileDoesNotQueryItAgain() {
    tools.queryNext(ToolOutcomeFixture.TILE);
    tools.queryNext(ToolOutcomeFixture.TILE);

    assertThat(fixture.getFeedback().getEvents()).containsExactly(RecordingToolFeedback.QUERY);
  }
}
