package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** What a tool dragged across the map builds, and what Ctrl does to it. */
class ToolDragTest {
  private final ToolFixture fixture = new ToolFixture();

  private void dragDiagonally(int modifiers) {
    fixture.flatLand();
    fixture.getTools().setTool(MicropolisTool.PARK);
    fixture.getStrokes().press(fixture.mouse(MouseEvent.MOUSE_PRESSED, MouseEvent.BUTTON1, 10));
    MouseEvent end = fixture.mouse(MouseEvent.MOUSE_RELEASED, MouseEvent.BUTTON1, 13);
    MouseEvent held =
        new MouseEvent(
            fixture.getMap(),
            MouseEvent.MOUSE_RELEASED,
            0L,
            modifiers,
            end.getX(),
            end.getY(),
            1,
            false,
            MouseEvent.BUTTON1);
    fixture.getStrokes().drag(fixture.mouse(MouseEvent.MOUSE_DRAGGED, MouseEvent.BUTTON1, 13));
    fixture.getStrokes().release(held);
  }

  @Test
  void parksFillTheDraggedArea() {
    dragDiagonally(0);

    assertThat(fixture.getCity().getBudget().getTotalFunds()).isEqualTo(1_000_000 - 16 * 10);
  }

  @Test
  void parksGrowInAStraightLineWithCtrl() {
    dragDiagonally(InputEvent.CTRL_DOWN_MASK);

    assertThat(fixture.getCity().getBudget().getTotalFunds()).isEqualTo(1_000_000 - 4 * 10);
  }
}
