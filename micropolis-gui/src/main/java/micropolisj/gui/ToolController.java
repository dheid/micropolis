package micropolisj.gui;

import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import java.util.function.Supplier;
import micropolisj.engine.Micropolis;
import micropolisj.engine.event.MicropolisMessage;
import micropolisj.engine.event.Sound;
import micropolisj.engine.map.CityLocation;
import micropolisj.engine.map.CityRect;
import micropolisj.engine.tool.MicropolisTool;
import micropolisj.engine.tool.ToolResult;
import micropolisj.engine.tool.ToolStroke;
import micropolisj.gui.render.MicropolisDrawingArea;
import org.jspecify.annotations.Nullable;

/** Applies the selected tool to the map as the player uses the mouse on it. */
final class ToolController {

  private final MicropolisDrawingArea map;
  private final Supplier<Micropolis> city;
  private final Effects effects;

  private @Nullable MicropolisTool tool;

  private @Nullable ToolStroke stroke;
  private @Nullable Runnable afterStroke;
  // where the tool was last applied during the current drag
  private int lastX;
  private int lastY;

  /** What using a tool causes outside of the map. */
  interface Effects {
    void queried(int x, int y);

    /** Whether the player wants to bulldoze a large building. */
    boolean confirmDemolition();

    void built();

    void message(MicropolisMessage message);

    void sound(Sound sound, CityLocation location);
  }

  ToolController(MicropolisDrawingArea map, Supplier<Micropolis> city, Effects effects) {
    this.map = map;
    this.city = city;
    this.effects = effects;
  }

  void select(MicropolisTool newTool) {
    tool = newTool;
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
      query(map.getCityLocation(event.getX(), event.getY()));
      return;
    }
    if (event.getButton() != MouseEvent.BUTTON1 || tool == null) {
      return;
    }
    CityLocation location = map.getCityLocation(event.getX(), event.getY());
    if (tool == MicropolisTool.QUERY) {
      query(location);
      stroke = null;
    } else {
      stroke = tool.beginStroke(city.get(), location.getX(), location.getY());
      preview(stroke, tool);
    }
    lastX = location.getX();
    lastY = location.getY();
  }

  void drag(MouseEvent event) {
    if (tool == null || (event.getModifiersEx() & InputEvent.BUTTON1_DOWN_MASK) == 0) {
      return;
    }
    CityLocation location = map.getCityLocation(event.getX(), event.getY());
    if (location.getX() == lastX && location.getY() == lastY) {
      return;
    }
    if (stroke != null) {
      stroke.dragTo(location.getX(), location.getY());
      preview(stroke, tool);
    } else if (tool == MicropolisTool.QUERY) {
      query(location);
    }
    lastX = location.getX();
    lastY = location.getY();
  }

  void hover(MouseEvent event) {
    if (tool == null || tool == MicropolisTool.QUERY) {
      map.clearToolCursor();
      return;
    }
    CityLocation location = map.getCityLocation(event.getX(), event.getY());
    int size = tool.getSize();
    // buildings of three tiles and more are placed around the pointer
    int offset = size >= 3 ? 1 : 0;
    map.setToolCursor(
        new CityRect(location.getX() - offset, location.getY() - offset, size, size), tool);
  }

  void release(MouseEvent event) {
    if (stroke != null) {
      // the stroke stays current while the player is asked, so that work waiting for it waits on
      if (!stroke.demolishesLargeBuilding() || effects.confirmDemolition()) {
        report(stroke.apply(), stroke.getLocation());
      }
      map.setToolPreview(null);
      stroke = null;
    }
    hover(event);
    if (afterStroke != null) {
      Runnable action = afterStroke;
      afterStroke = null;
      action.run();
    }
  }

  private void query(CityLocation location) {
    if (city.get().testBounds(location.getX(), location.getY())) {
      effects.queried(location.getX(), location.getY());
    }
  }

  private void preview(ToolStroke drawn, MicropolisTool used) {
    map.setToolCursor(drawn.getBounds(), used);
    map.setToolPreview(drawn.getPreview());
  }

  private void report(ToolResult result, CityLocation location) {
    switch (result) {
      case SUCCESS -> {
        effects.sound(tool == MicropolisTool.BULLDOZER ? Sound.BULLDOZE : Sound.BUILD, location);
        effects.built();
      }
      case UH_OH -> {
        effects.message(MicropolisMessage.BULLDOZE_FIRST);
        effects.sound(Sound.UHUH, location);
      }
      case INSUFFICIENT_FUNDS -> {
        effects.message(MicropolisMessage.INSUFFICIENT_FUNDS);
        effects.sound(Sound.SORRY, location);
      }
      case NONE -> {}
    }
  }
}
