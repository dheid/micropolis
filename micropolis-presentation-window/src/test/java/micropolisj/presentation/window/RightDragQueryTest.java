package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.event.MouseEvent;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** Sweeping over the map with the right button asks what stands on each tile. */
class RightDragQueryTest {
  private final ToolFixture fixture = new ToolFixture();

  private void press(int button, int x) {
    fixture.getStrokes().press(fixture.mouse(MouseEvent.MOUSE_PRESSED, button, x));
  }

  private void drag(int button, int x) {
    fixture.getStrokes().drag(fixture.mouse(MouseEvent.MOUSE_DRAGGED, button, x));
  }

  @Test
  void queriesEveryTileOnce() {
    press(MouseEvent.BUTTON3, 10);
    drag(MouseEvent.BUTTON3, 10);
    drag(MouseEvent.BUTTON3, 11);
    drag(MouseEvent.BUTTON3, 11);
    drag(MouseEvent.BUTTON3, 12);

    assertThat(fixture.getFeedback().getEvents())
        .containsExactly(
            RecordingToolFeedback.QUERY, RecordingToolFeedback.QUERY, RecordingToolFeedback.QUERY);
  }

  @Test
  void leavesTheStrokeOfTheSelectedToolOpen() {
    fixture.flatLand();
    fixture.getTools().setTool(MicropolisTool.ROADS);
    press(MouseEvent.BUTTON1, 10);
    press(MouseEvent.BUTTON3, 10);
    drag(MouseEvent.BUTTON3, 11);
    fixture.getStrokes().release(fixture.mouse(MouseEvent.MOUSE_RELEASED, MouseEvent.BUTTON3, 11));

    assertThat(fixture.getTools().isDrawing()).isTrue();
  }
}
