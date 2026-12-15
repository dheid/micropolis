package micropolisj.presentation.window;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.util.function.Consumer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.prompt.ErrorReporter;
import micropolisj.presentation.views.input.MapCursor;
import micropolisj.subsystem.render.MicropolisDrawingArea;

/** Hands the mouse input on the map to the panning, the tools and the wheel. */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class MapMouseListener extends MouseAdapter {
  private final MouseStrokes strokes;
  private final MapCursor cursor;
  private final DragPanner panner;
  private final MicropolisDrawingArea map;
  private final Consumer<MouseWheelEvent> wheel;
  private final ErrorReporter errors;

  @Override
  public void mousePressed(MouseEvent event) {
    errors.guard(() -> {
      // the keys that act on the map need the focus
      map.requestFocusInWindow();
      if (!panner.press(event)) {
        follow(event);
        strokes.press(event);
      }
    });
  }

  @Override
  public void mouseReleased(MouseEvent event) {
    errors.guard(() -> {
      if (!panner.release(event)) {
        strokes.release(event);
      }
    });
  }

  @Override
  public void mouseDragged(MouseEvent event) {
    errors.guard(() -> {
      if (!panner.drag(event)) {
        follow(event);
        strokes.drag(event);
      }
    });
  }

  @Override
  public void mouseMoved(MouseEvent event) {
    errors.guard(() -> {
      follow(event);
      strokes.pointAt(event.getPoint());
    });
  }

  @Override
  public void mouseExited(MouseEvent event) {
    errors.guard(map::clearToolCursor);
  }

  @Override
  public void mouseWheelMoved(MouseWheelEvent event) {
    errors.guard(() -> wheel.accept(event));
  }

  // the keys carry on where the mouse last acted
  private void follow(MouseEvent event) {
    cursor.placeAt(strokes.tileAt(event.getPoint()));
  }
}
