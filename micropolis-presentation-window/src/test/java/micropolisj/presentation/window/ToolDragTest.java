package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.map.PointerButton;
import org.junit.jupiter.api.Test;

/** What a tool dragged across the map builds, and what Ctrl does to it. */
class ToolDragTest {
  private static final boolean CONTROL = true;
  private static final boolean PLAIN = false;

  private final ToolFixture fixture = new ToolFixture();

  private void dragDiagonally(boolean control) {
    fixture.flatLand();
    fixture.getTools().setTool(MicropolisTool.PARK);
    fixture.press(PointerButton.PRIMARY, 10);
    fixture.drag(PointerButton.PRIMARY, 13);
    fixture.getStrokes().release(PointerButton.PRIMARY, ToolFixture.pointerAt(13, control));
  }

  @Test
  void parksFillTheDraggedArea() {
    dragDiagonally(PLAIN);

    assertThat(fixture.getCity().getBudget().getTotalFunds()).isEqualTo(1_000_000 - 16 * 10);
  }

  @Test
  void parksGrowInAStraightLineWithCtrl() {
    dragDiagonally(CONTROL);

    assertThat(fixture.getCity().getBudget().getTotalFunds()).isEqualTo(1_000_000 - 4 * 10);
  }
}
