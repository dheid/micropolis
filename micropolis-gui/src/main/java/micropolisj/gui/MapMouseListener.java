package micropolisj.gui;

import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.util.function.BiConsumer;
import micropolisj.gui.prompt.ErrorReporter;
import micropolisj.gui.render.MicropolisDrawingArea;

/** Hands the mouse input on the map to the tools and the zoom. */
final class MapMouseListener extends MouseAdapter {
  private final ToolController tools;
  private final MicropolisDrawingArea map;
  private final BiConsumer<Integer, Point> zoom;
  private final ErrorReporter errors;

  MapMouseListener(
      ToolController tools,
      MicropolisDrawingArea map,
      BiConsumer<Integer, Point> zoom,
      ErrorReporter errors) {
    this.tools = tools;
    this.map = map;
    this.zoom = zoom;
    this.errors = errors;
  }

  @Override
  public void mousePressed(MouseEvent event) {
    errors.guard(() -> tools.press(event));
  }

  @Override
  public void mouseReleased(MouseEvent event) {
    errors.guard(() -> tools.release(event));
  }

  @Override
  public void mouseDragged(MouseEvent event) {
    errors.guard(() -> tools.drag(event));
  }

  @Override
  public void mouseMoved(MouseEvent event) {
    errors.guard(() -> tools.hover(event));
  }

  @Override
  public void mouseExited(MouseEvent event) {
    errors.guard(map::clearToolCursor);
  }

  @Override
  public void mouseWheelMoved(MouseWheelEvent event) {
    errors.guard(() -> zoom.accept(event.getWheelRotation() < 0 ? 1 : -1, event.getPoint()));
  }
}
