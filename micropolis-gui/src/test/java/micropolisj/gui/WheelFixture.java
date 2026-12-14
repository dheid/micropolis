package micropolisj.gui;

import java.awt.Dimension;
import java.awt.Point;
import java.awt.event.MouseWheelEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import lombok.Getter;
import lombok.Setter;
import micropolisj.gui.setting.WheelMode;

/** A wheel over a map that is larger than the view, scrolled to its middle. */
final class WheelFixture {

  private final JScrollPane scroll = new JScrollPane(new JPanel());
  @Getter private final List<Integer> zooms = new ArrayList<>();
  @Setter private WheelMode mode = WheelMode.AUTOMATIC;
  private final MapWheel wheel;

  WheelFixture() {
    scroll.getViewport().getView().setPreferredSize(new Dimension(2000, 2000));
    scroll.setSize(200, 200);
    scroll.doLayout();
    scroll.getViewport().doLayout();
    scroll.getViewport().setViewPosition(new Point(500, 500));
    wheel = new MapWheel(() -> mode, (direction, point) -> zooms.add(direction), scroll);
  }

  Point position() {
    return scroll.getViewport().getViewPosition();
  }

  void turn(double rotation) {
    turn(rotation, 0, 0L);
  }

  void turn(double rotation, int modifiers, long when) {
    wheel.turn(
        new MouseWheelEvent(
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
            rotation));
  }
}
