package micropolisj.gui;

import java.awt.Point;
import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import java.util.function.Supplier;
import lombok.AccessLevel;
import lombok.Setter;
import micropolisj.engine.Micropolis;
import micropolisj.engine.map.CityLocation;
import micropolisj.engine.map.CityRect;
import micropolisj.engine.tool.MicropolisTool;
import micropolisj.engine.tool.ToolStroke;
import micropolisj.gui.render.MicropolisDrawingArea;
import org.jspecify.annotations.Nullable;

/** Applies the selected tool to the map as the player uses the mouse on it. */
final class ToolController {

  private final MicropolisDrawingArea map;
  private final Supplier<Micropolis> city;
  private final ToolOutcome outcome;

  @Setter(AccessLevel.PACKAGE)
  private @Nullable MicropolisTool tool;

  private @Nullable ToolStroke stroke;
  private @Nullable Runnable afterStroke;
  // where the tool was last applied during the current drag
  private int lastX;
  private int lastY;

  ToolController(MicropolisDrawingArea map, Supplier<Micropolis> city, ToolFeedback effects) {
    this.map = map;
    this.city = city;
    outcome = new ToolOutcome(city, effects);
  }

  /**
   * Aborts the stroke being drawn.
   *
   * @return whether there was one
   */
  boolean cancelStroke() {
    if (stroke == null) {
      return false;
    }
    stroke = null;
    map.setToolPreview(null);
    map.clearToolCursor();
    return true;
  }

  /** Runs {@code action} now, or once the player has finished the stroke being drawn. */
  void whenIdle(Runnable action) {
    if (stroke == null) {
      action.run();
    } else {
      afterStroke = action;
    }
  }

  void press(MouseEvent event) {
    if (event.getButton() == MouseEvent.BUTTON3) {
      outcome.query(map.getCityLocation(event.getX(), event.getY()));
      return;
    }
    if (event.getButton() != MouseEvent.BUTTON1 || tool == null) {
      return;
    }
    CityLocation location = map.getCityLocation(event.getX(), event.getY());
    if (tool == MicropolisTool.QUERY) {
      outcome.query(location);
      stroke = null;
    } else {
      stroke = tool.beginStroke(city.get(), location.getX(), location.getY());
      stroke.setStraight(isStraight(event));
      preview(stroke);
    }
    lastX = location.getX();
    lastY = location.getY();
  }

  void drag(MouseEvent event) {
    if (tool == null || (event.getModifiersEx() & InputEvent.BUTTON1_DOWN_MASK) == 0) {
      return;
    }
    CityLocation location = map.getCityLocation(event.getX(), event.getY());
    boolean turned = stroke != null && stroke.isStraight() != isStraight(event);
    if (location.getX() == lastX && location.getY() == lastY && !turned) {
      return;
    }
    if (stroke != null) {
      stroke.setStraight(isStraight(event));
      stroke.dragTo(location.getX(), location.getY());
      preview(stroke);
    } else if (tool == MicropolisTool.QUERY) {
      outcome.query(location);
    }
    lastX = location.getX();
    lastY = location.getY();
  }

  /** Shows where the tool would be used at the given pixel of the map. */
  void pointAt(Point pixel) {
    if (tool == null || tool == MicropolisTool.QUERY) {
      map.clearToolCursor();
      return;
    }
    CityLocation location = map.getCityLocation(pixel.x, pixel.y);
    int size = tool.getSize();
    // buildings of three tiles and more are placed around the pointer
    int offset = size >= 3 ? 1 : 0;
    map.setToolCursor(
        new CityRect(location.getX() - offset, location.getY() - offset, size, size), tool);
  }

  /** Uses the tool once at the given pixel of the map, unless a stroke is being drawn. */
  void applyAt(Point pixel) {
    if (stroke != null || tool == null) {
      return;
    }
    CityLocation location = map.getCityLocation(pixel.x, pixel.y);
    if (tool == MicropolisTool.QUERY) {
      outcome.query(location);
      return;
    }
    stroke = tool.beginStroke(city.get(), location.getX(), location.getY());
    finishAt(pixel);
  }

  void release(MouseEvent event) {
    if (stroke != null) {
      stroke.setStraight(isStraight(event));
    }
    finishAt(event.getPoint());
  }

  private void finishAt(Point pixel) {
    if (stroke != null) {
      // the stroke stays current while the player is asked, so that work waiting for it waits on
      outcome.apply(stroke);
      map.setToolPreview(null);
      stroke = null;
    }
    pointAt(pixel);
    if (afterStroke != null) {
      Runnable action = afterStroke;
      afterStroke = null;
      action.run();
    }
  }

  private static boolean isStraight(MouseEvent event) {
    return (event.getModifiersEx() & InputEvent.CTRL_DOWN_MASK) != 0;
  }

  // the stroke keeps its tool, even if a key selects another one in the meantime
  private void preview(ToolStroke drawn) {
    map.setToolCursor(drawn.getBounds(), drawn.getTool());
    map.setToolPreview(drawn.getPreview());
  }
}
