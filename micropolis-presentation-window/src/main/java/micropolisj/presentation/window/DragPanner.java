package micropolisj.presentation.window;

import java.awt.event.MouseEvent;
import java.util.function.BooleanSupplier;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

/** Drags the map with the middle mouse button, or with the left one while Space is held. */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class DragPanner {
  private final JScrollPane scroll;
  private final BooleanSupplier spaceHeld;

  // the button that drags the map, or NOBUTTON while it is not dragged
  private int button = MouseEvent.NOBUTTON;
  private int dragX;
  private int dragY;

  boolean isPanning() {
    return button != MouseEvent.NOBUTTON;
  }

  /** Returns whether the event belongs to the panning and is no business of the tools. */
  boolean press(MouseEvent event) {
    if (isPanning() || !drags(event.getButton())) {
      return false;
    }
    button = event.getButton();
    dragX = event.getX();
    dragY = event.getY();
    return true;
  }

  /** The map moves under the pointer, so the spot taken hold of keeps its map coordinates. */
  boolean drag(MouseEvent event) {
    if (!isPanning()) {
      return false;
    }
    move(scroll.getHorizontalScrollBar(), dragX - event.getX());
    move(scroll.getVerticalScrollBar(), dragY - event.getY());
    return true;
  }

  boolean release(MouseEvent event) {
    if (!isPanning() || event.getButton() != button) {
      return false;
    }
    button = MouseEvent.NOBUTTON;
    return true;
  }

  private boolean drags(int pressed) {
    return pressed == MouseEvent.BUTTON2
        || (pressed == MouseEvent.BUTTON1 && spaceHeld.getAsBoolean());
  }

  private static void move(JScrollBar bar, int pixels) {
    bar.setValue(bar.getValue() + pixels);
  }
}
