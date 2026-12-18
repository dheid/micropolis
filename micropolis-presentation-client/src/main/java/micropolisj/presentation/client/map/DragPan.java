package micropolisj.presentation.client.map;

import java.util.function.BooleanSupplier;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;

/** Drags the map with the middle mouse button, or with the primary one while Space is held. */
@RequiredArgsConstructor
public final class DragPan {
  private final MapView view;
  private final BooleanSupplier spaceHeld;
  // the button that drags the map, or null while it is not dragged
  private @Nullable PointerButton button;
  private int lastX;
  private int lastY;

  /** Whether a button drags the map. */
  public boolean isPanning() {
    return button != null;
  }

  /** Returns whether the press belongs to the panning and is no business of the tools. */
  public boolean press(PointerButton pressed, int x, int y) {
    if (isPanning() || !drags(pressed)) {
      return false;
    }
    button = pressed;
    lastX = x;
    lastY = y;
    return true;
  }

  /** The map moves with the pointer, so the spot taken hold of stays under it. */
  public boolean drag(int x, int y) {
    if (!isPanning()) {
      return false;
    }
    view.scrollBy(lastX - x, lastY - y);
    lastX = x;
    lastY = y;
    return true;
  }

  /** Returns whether the release ended the panning. */
  public boolean release(PointerButton released) {
    if (button != released) {
      return false;
    }
    button = null;
    return true;
  }

  private boolean drags(PointerButton pressed) {
    return pressed == PointerButton.MIDDLE
        || (pressed == PointerButton.PRIMARY && spaceHeld.getAsBoolean());
  }
}
