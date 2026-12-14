package micropolisj.gui;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.util.function.Consumer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.gui.prompt.ErrorReporter;
import micropolisj.gui.render.MicropolisDrawingArea;

/** Hands the mouse input on the map to the panning, the tools and the wheel. */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class MapMouseListener extends MouseAdapter {
  private final ToolController tools;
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
        tools.press(event);
      }
    });
  }

  @Override
  public void mouseReleased(MouseEvent event) {
    errors.guard(() -> {
      if (!panner.release(event)) {
        tools.release(event);
      }
    });
  }

  @Override
  public void mouseDragged(MouseEvent event) {
    errors.guard(() -> {
      if (!panner.drag(event)) {
        tools.drag(event);
      }
    });
  }

  @Override
  public void mouseMoved(MouseEvent event) {
    errors.guard(() -> tools.pointAt(event.getPoint()));
  }

  @Override
  public void mouseExited(MouseEvent event) {
    errors.guard(map::clearToolCursor);
  }

  @Override
  public void mouseWheelMoved(MouseWheelEvent event) {
    errors.guard(() -> wheel.accept(event));
  }
}
