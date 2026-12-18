package micropolisj.presentation.client.map;

import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.setting.WheelMode;

/**
 * Turns wheel events on the map into panning or zooming. A touchpad reports fractions of a wheel
 * step, or sideways movement as a wheel with Shift held; a mouse wheel reports whole steps. Control
 * always zooms, which is also how Windows reports a pinch.
 */
@RequiredArgsConstructor
public final class MapWheel {
  private static final int PIXELS_PER_STEP = 48;
  private static final double WHOLE_STEP = 1;

  /** A touchpad gesture may report whole steps in between, so it is remembered this long. */
  private static final long GESTURE_PAUSE_MILLIS = 500;

  private final Supplier<WheelMode> mode;
  private final ZoomAround zoom;
  private final MapView view;
  private long lastTouchpadEvent = -GESTURE_PAUSE_MILLIS - 1;
  private double panX;
  private double panY;
  private double zoomSteps;

  /** Pans or zooms the map. */
  public void turn(WheelTurn turn) {
    if (!turn.control() && pans(turn)) {
      pan(turn);
    } else {
      zoomBy(turn);
    }
  }

  private boolean pans(WheelTurn turn) {
    return switch (mode.get()) {
      case PAN -> true;
      case ZOOM -> false;
      case AUTOMATIC -> fromTouchpad(turn);
    };
  }

  private boolean fromTouchpad(WheelTurn turn) {
    boolean touchpad =
        turn.shift()
            || turn.rotation() % 1 != 0
            || turn.when() - lastTouchpadEvent <= GESTURE_PAUSE_MILLIS;
    if (touchpad) {
      lastTouchpadEvent = turn.when();
    }
    return touchpad;
  }

  private void pan(WheelTurn turn) {
    double pixels = turn.rotation() * PIXELS_PER_STEP;
    if (turn.shift()) {
      panX += pixels;
    } else {
      panY += pixels;
    }
    int x = (int) Math.round(panX);
    int y = (int) Math.round(panY);
    panX -= x;
    panY -= y;
    view.scrollBy(x, y);
  }

  private void zoomBy(WheelTurn turn) {
    zoomSteps += turn.rotation();
    if (Math.abs(zoomSteps) >= WHOLE_STEP) {
      zoom.step(zoomSteps < 0 ? 1 : -1, turn.x(), turn.y());
      zoomSteps = 0;
    }
  }
}
