package micropolisj.presentation.window;

import java.awt.Dimension;
import java.awt.Point;
import java.awt.event.MouseWheelEvent;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import javax.swing.JScrollPane;
import javax.swing.JViewport;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.setting.WheelMode;

/**
 * Turns wheel events on the map into panning or zooming. A touchpad reports fractions of a wheel
 * step, or sideways movement as a wheel with Shift held; a mouse wheel reports whole steps. Control
 * always zooms, which is also how Windows reports a pinch.
 */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class MapWheel {
  private static final int PIXELS_PER_STEP = 48;
  private static final double WHOLE_STEP = 1;

  /** A touchpad gesture may report whole steps in between, so it is remembered this long. */
  private static final long GESTURE_PAUSE_MILLIS = 500;

  private final Supplier<WheelMode> mode;
  private final BiConsumer<Integer, Point> zoom;
  private final JScrollPane scroll;

  private long lastTouchpadEvent = -GESTURE_PAUSE_MILLIS - 1;
  private double panX;
  private double panY;
  private double zoomSteps;

  void turn(MouseWheelEvent event) {
    if (!event.isControlDown() && pans(event)) {
      pan(event);
    } else {
      zoomBy(event);
    }
  }

  private boolean pans(MouseWheelEvent event) {
    return switch (mode.get()) {
      case PAN -> true;
      case ZOOM -> false;
      case AUTOMATIC -> fromTouchpad(event);
    };
  }

  private boolean fromTouchpad(MouseWheelEvent event) {
    double rotation = event.getPreciseWheelRotation();
    boolean touchpad =
        event.isShiftDown()
            || rotation % 1 != 0
            || event.getWhen() - lastTouchpadEvent <= GESTURE_PAUSE_MILLIS;
    if (touchpad) {
      lastTouchpadEvent = event.getWhen();
    }
    return touchpad;
  }

  private void pan(MouseWheelEvent event) {
    double pixels = event.getPreciseWheelRotation() * PIXELS_PER_STEP;
    if (event.isShiftDown()) {
      panX += pixels;
    } else {
      panY += pixels;
    }
    int x = (int) Math.round(panX);
    int y = (int) Math.round(panY);
    panX -= x;
    panY -= y;

    JViewport viewport = scroll.getViewport();
    Point position = viewport.getViewPosition();
    Dimension map = viewport.getViewSize();
    Dimension visible = viewport.getExtentSize();
    position.x = Math.clamp(position.x + x, 0, Math.max(0, map.width - visible.width));
    position.y = Math.clamp(position.y + y, 0, Math.max(0, map.height - visible.height));
    viewport.setViewPosition(position);
  }

  private void zoomBy(MouseWheelEvent event) {
    zoomSteps += event.getPreciseWheelRotation();
    if (Math.abs(zoomSteps) >= WHOLE_STEP) {
      zoom.accept(zoomSteps < 0 ? 1 : -1, event.getPoint());
      zoomSteps = 0;
    }
  }
}
