package micropolisj.gui;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Point;
import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import javax.swing.JScrollPane;
import micropolisj.engine.Micropolis;
import org.jspecify.annotations.NullMarked;
import org.junit.jupiter.api.Test;

@NullMarked
class DragPannerTest {
  private final MicropolisDrawingArea area =
      new MicropolisDrawingArea(new Micropolis(new java.util.Random(1)));
  private final JScrollPane scrollPane = new JScrollPane(area);

  @Test
  void draggingWithTheMiddleButtonScrollsTheMap() {
    layOut();

    drag(MouseEvent.BUTTON2);

    assertThat(scrollPane.getViewport().getViewPosition()).isEqualTo(new Point(30, 20));
  }

  @Test
  void draggingWithTheLeftButtonKeepsTheMapInPlace() {
    layOut();

    drag(MouseEvent.BUTTON1);

    assertThat(scrollPane.getViewport().getViewPosition()).isEqualTo(new Point(0, 0));
  }

  private void layOut() {
    scrollPane.setSize(200, 200);
    scrollPane.doLayout();
    scrollPane.getViewport().doLayout();
  }

  private void drag(int button) {
    dispatch(MouseEvent.MOUSE_PRESSED, 100, 100, button);
    dispatch(MouseEvent.MOUSE_DRAGGED, 70, 80, button);
    dispatch(MouseEvent.MOUSE_RELEASED, 70, 80, button);
  }

  private void dispatch(int id, int x, int y, int button) {
    int modifiers = InputEvent.getMaskForButton(button);
    area.dispatchEvent(new MouseEvent(area, id, 0, modifiers, x, y, 1, false, button));
  }
}
