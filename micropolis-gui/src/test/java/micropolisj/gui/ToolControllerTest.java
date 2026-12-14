package micropolisj.gui;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.event.MouseEvent;
import micropolisj.engine.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

class ToolControllerTest {
  private static final String LATER = "later";

  private final ToolFixture fixture = new ToolFixture();

  @Test
  void rightClickQueriesTheZone() {
    fixture.click(MouseEvent.BUTTON3);

    assertThat(fixture.getFeedback().getEvents()).containsExactly(RecordingToolFeedback.QUERY);
  }

  @Test
  void aCancelledStrokeBuildsNothing() {
    fixture.flatLand();
    fixture.getTools().setTool(MicropolisTool.ROADS);
    fixture.getTools().press(fixture.mouse(MouseEvent.MOUSE_PRESSED, MouseEvent.BUTTON1, 10));
    fixture.getTools().cancelStroke();
    fixture.getTools().release(fixture.mouse(MouseEvent.MOUSE_RELEASED, MouseEvent.BUTTON1, 10));

    assertThat(fixture.getFeedback().getEvents()).isEmpty();
  }

  @Test
  void thereIsNothingToCancelWithoutAStroke() {
    assertThat(fixture.getTools().cancelStroke()).isFalse();
  }

  @Test
  void postponesWorkUntilTheStrokeIsFinished() {
    fixture.getTools().setTool(MicropolisTool.ROADS);
    fixture.getTools().press(fixture.mouse(MouseEvent.MOUSE_PRESSED, MouseEvent.BUTTON1, 10));
    fixture.getTools().whenIdle(() -> fixture.getFeedback().getEvents().add(LATER));

    assertThat(fixture.getFeedback().getEvents()).isEmpty();
  }

  @Test
  void runsPostponedWorkAfterTheStroke() {
    fixture.getTools().setTool(MicropolisTool.ROADS);
    fixture.getTools().press(fixture.mouse(MouseEvent.MOUSE_PRESSED, MouseEvent.BUTTON1, 10));
    fixture.getTools().whenIdle(() -> fixture.getFeedback().getEvents().add(LATER));
    fixture.getTools().release(fixture.mouse(MouseEvent.MOUSE_RELEASED, MouseEvent.BUTTON1, 10));

    assertThat(fixture.getFeedback().getEvents()).endsWith(LATER);
  }

  @Test
  void draggingTheQueryToolQueriesEveryNewTile() {
    fixture.getTools().setTool(MicropolisTool.QUERY);
    fixture.getTools().press(fixture.mouse(MouseEvent.MOUSE_PRESSED, MouseEvent.BUTTON1, 10));
    fixture.getTools().drag(fixture.mouse(MouseEvent.MOUSE_DRAGGED, MouseEvent.BUTTON1, 11));

    assertThat(fixture.getFeedback().getEvents())
        .containsExactly(RecordingToolFeedback.QUERY, RecordingToolFeedback.QUERY);
  }
}
