package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.map.PointerButton;
import org.junit.jupiter.api.Test;

/** Sweeping over the map with the right button asks what stands on each tile. */
class RightDragQueryTest {
  private final ToolFixture fixture = new ToolFixture();

  @Test
  void queriesEveryTileOnce() {
    fixture.press(PointerButton.SECONDARY, 10);
    fixture.drag(PointerButton.SECONDARY, 10);
    fixture.drag(PointerButton.SECONDARY, 11);
    fixture.drag(PointerButton.SECONDARY, 11);
    fixture.drag(PointerButton.SECONDARY, 12);

    assertThat(fixture.getFeedback().getEvents())
        .containsExactly(
            RecordingToolFeedback.QUERY, RecordingToolFeedback.QUERY, RecordingToolFeedback.QUERY);
  }

  @Test
  void leavesTheStrokeOfTheSelectedToolOpen() {
    fixture.flatLand();
    fixture.getTools().setTool(MicropolisTool.ROADS);
    fixture.press(PointerButton.PRIMARY, 10);
    fixture.press(PointerButton.SECONDARY, 10);
    fixture.drag(PointerButton.SECONDARY, 11);
    fixture
        .getStrokes()
        .release(PointerButton.SECONDARY, ToolFixture.pointerAt(11, /* control= */ false));

    assertThat(fixture.getTools().isDrawing()).isTrue();
  }
}
