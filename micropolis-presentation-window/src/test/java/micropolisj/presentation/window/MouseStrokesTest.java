package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.event.MouseEvent;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

class MouseStrokesTest {

  private final ToolFixture fixture = new ToolFixture();

  @Test
  void rightClickQueriesTheZone() {
    fixture.click(MouseEvent.BUTTON3);

    assertThat(fixture.getFeedback().getEvents()).containsExactly(RecordingToolFeedback.QUERY);
  }

  @Test
  void otherMouseButtonsBuildNothing() {
    fixture.flatLand();
    fixture.getTools().setTool(MicropolisTool.ROADS);
    fixture.click(MouseEvent.BUTTON2);

    assertThat(fixture.getCity().getBudget().getTotalFunds()).isEqualTo(1_000_000);
  }

  @Test
  void draggingTheQueryToolQueriesEveryNewTile() {
    fixture.getTools().setTool(MicropolisTool.QUERY);
    fixture.getStrokes().press(fixture.mouse(MouseEvent.MOUSE_PRESSED, MouseEvent.BUTTON1, 10));
    fixture.getStrokes().drag(fixture.mouse(MouseEvent.MOUSE_DRAGGED, MouseEvent.BUTTON1, 11));

    assertThat(fixture.getFeedback().getEvents())
        .containsExactly(RecordingToolFeedback.QUERY, RecordingToolFeedback.QUERY);
  }
}
