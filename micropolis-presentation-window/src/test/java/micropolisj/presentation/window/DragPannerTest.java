package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Point;
import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import java.lang.reflect.InvocationTargetException;
import java.util.Random;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import micropolisj.gameplay.City;
import micropolisj.subsystem.render.MicropolisDrawingArea;
import micropolisj.testing.CityMaps;
import org.junit.jupiter.api.Test;

class DragPannerTest {
  private final MicropolisDrawingArea area = CityMaps.drawingArea(new City(new Random(1)));
  private final JScrollPane scroll = new JScrollPane(area);

  @Test
  void draggingWithTheMiddleButtonScrollsTheMap()
      throws InterruptedException, InvocationTargetException {
    layOutAndDrag(new DragPanner(scroll, () -> false), MouseEvent.BUTTON2);

    assertThat(scroll.getViewport().getViewPosition()).isEqualTo(new Point(30, 20));
  }

  @Test
  void draggingWithTheLeftButtonWhileSpaceIsHeldScrollsTheMap()
      throws InterruptedException, InvocationTargetException {
    layOutAndDrag(new DragPanner(scroll, () -> true), MouseEvent.BUTTON1);

    assertThat(scroll.getViewport().getViewPosition()).isEqualTo(new Point(30, 20));
  }

  @Test
  void draggingWithTheLeftButtonKeepsTheMapInPlace()
      throws InterruptedException, InvocationTargetException {
    layOutAndDrag(new DragPanner(scroll, () -> false), MouseEvent.BUTTON1);

    assertThat(scroll.getViewport().getViewPosition()).isEqualTo(new Point(0, 0));
  }

  @Test
  void releasingAnotherButtonLeavesThePanningGoing() {
    DragPanner panner = new DragPanner(scroll, () -> false);
    panner.press(event(MouseEvent.MOUSE_PRESSED, 100, 100, MouseEvent.BUTTON2));

    panner.release(event(MouseEvent.MOUSE_RELEASED, 100, 100, MouseEvent.BUTTON1));

    assertThat(panner.isPanning()).isTrue();
  }

  @Test
  void releasingTheDraggingButtonEndsThePanning() {
    DragPanner panner = new DragPanner(scroll, () -> false);
    panner.press(event(MouseEvent.MOUSE_PRESSED, 100, 100, MouseEvent.BUTTON2));

    panner.release(event(MouseEvent.MOUSE_RELEASED, 100, 100, MouseEvent.BUTTON2));

    assertThat(panner.isPanning()).isFalse();
  }

  /** Runs on the event dispatch thread, which otherwise races with the scroll pane updates. */
  private void layOutAndDrag(DragPanner panner, int button)
      throws InterruptedException, InvocationTargetException {
    SwingUtilities.invokeAndWait(() -> {
      scroll.setSize(200, 200);
      scroll.doLayout();
      scroll.getViewport().doLayout();
      panner.press(event(MouseEvent.MOUSE_PRESSED, 100, 100, button));
      panner.drag(event(MouseEvent.MOUSE_DRAGGED, 70, 80, button));
      panner.release(event(MouseEvent.MOUSE_RELEASED, 70, 80, button));
    });
  }

  private MouseEvent event(int id, int x, int y, int button) {
    int modifiers = InputEvent.getMaskForButton(button);
    return new MouseEvent(area, id, 0, modifiers, x, y, 1, false, button);
  }
}
