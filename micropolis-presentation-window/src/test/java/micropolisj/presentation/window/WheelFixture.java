package micropolisj.presentation.window;

import com.google.common.util.concurrent.Uninterruptibles;
import java.awt.Dimension;
import java.awt.Point;
import java.awt.event.MouseWheelEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import lombok.Getter;
import lombok.Setter;
import micropolisj.presentation.client.setting.WheelMode;

/**
 * A wheel over a map that is larger than the view, scrolled to its middle. The view is only touched
 * on the event thread, because Swing delivers the resize events of the layout there later and would
 * otherwise update the view while a test scrolls it.
 */
final class WheelFixture {

  private final JScrollPane scroll = new JScrollPane(new JPanel());
  @Getter private final List<Integer> zooms = new ArrayList<>();
  @Setter private WheelMode mode = WheelMode.AUTOMATIC;
  private final MapWheel wheel;

  WheelFixture() {
    wheel = onEventThread(new FutureTask<>(this::layOut));
  }

  private MapWheel layOut() {
    scroll.getViewport().getView().setPreferredSize(new Dimension(2000, 2000));
    scroll.setSize(200, 200);
    scroll.doLayout();
    scroll.getViewport().doLayout();
    scroll.getViewport().setViewPosition(new Point(500, 500));
    return new MapWheel(() -> mode, (direction, point) -> zooms.add(direction), scroll);
  }

  Point position() {
    return onEventThread(new FutureTask<>(() -> scroll.getViewport().getViewPosition()));
  }

  void turn(double rotation) {
    turn(rotation, 0, 0L);
  }

  void turn(double rotation, int modifiers, long when) {
    onEventThread(new FutureTask<>(() -> wheel.turn(event(rotation, modifiers, when)), null));
  }

  private MouseWheelEvent event(double rotation, int modifiers, long when) {
    return new MouseWheelEvent(
        scroll,
        MouseWheelEvent.MOUSE_WHEEL,
        when,
        modifiers,
        1,
        1,
        0,
        0,
        0,
        false,
        MouseWheelEvent.WHEEL_UNIT_SCROLL,
        3,
        (int) rotation,
        rotation);
  }

  private static <T> T onEventThread(FutureTask<T> task) {
    SwingUtilities.invokeLater(task);
    try {
      return Uninterruptibles.getUninterruptibly(task);
    } catch (ExecutionException e) {
      throw new IllegalStateException("the event thread failed", e);
    }
  }
}
