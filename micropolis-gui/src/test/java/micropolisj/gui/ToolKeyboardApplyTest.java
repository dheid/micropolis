package micropolisj.gui;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Point;
import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import micropolisj.engine.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

class ToolKeyboardApplyTest {
  private final ToolFixture fixture = new ToolFixture();

  private Point pixelOfTile(int tile) {
    return fixture.mouse(MouseEvent.MOUSE_MOVED, MouseEvent.NOBUTTON, tile).getPoint();
  }

  private void dragDiagonally(int modifiers) {
    fixture.flatLand();
    fixture.getTools().setTool(MicropolisTool.PARK);
    fixture.getTools().press(fixture.mouse(MouseEvent.MOUSE_PRESSED, MouseEvent.BUTTON1, 10));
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
    fixture.getTools().drag(fixture.mouse(MouseEvent.MOUSE_DRAGGED, MouseEvent.BUTTON1, 13));
    fixture.getTools().release(held);
  }

  @Test
  void appliesTheToolAtThePointer() {
    fixture.flatLand();
    fixture.getTools().setTool(MicropolisTool.ROADS);
    fixture.getTools().applyAt(pixelOfTile(10));

    assertThat(fixture.getCity().getBudget().getTotalFunds()).isEqualTo(1_000_000 - 10);
  }

  @Test
  void queriesAtThePointer() {
    fixture.getTools().setTool(MicropolisTool.QUERY);
    fixture.getTools().applyAt(pixelOfTile(10));

    assertThat(fixture.getFeedback().getEvents()).containsExactly(RecordingToolFeedback.QUERY);
  }

  @Test
  void appliesNothingWithoutATool() {
    fixture.getTools().applyAt(pixelOfTile(10));

    assertThat(fixture.getFeedback().getEvents()).isEmpty();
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
