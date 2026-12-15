package micropolisj.presentation.window;

import java.awt.Point;
import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.CityLocation;
import micropolisj.presentation.client.tool.ToolController;
import micropolisj.subsystem.render.MicropolisDrawingArea;

/** Turns what the mouse does on the map into strokes of the selected tool. */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class MouseStrokes {

  private final MicropolisDrawingArea map;
  private final ToolController tools;

  void press(MouseEvent event) {
    if (event.getButton() == MouseEvent.BUTTON3) {
      tools.query(tileAt(event.getPoint()));
      return;
    }
    if (event.getButton() != MouseEvent.BUTTON1) {
      return;
    }
    tools.setStraightLine(isStraight(event));
    CityLocation at = tileAt(event.getPoint());
    tools.beginAt(at.getX(), at.getY());
  }

  void drag(MouseEvent event) {
    if ((event.getModifiersEx() & InputEvent.BUTTON3_DOWN_MASK) != 0) {
      tools.queryNext(tileAt(event.getPoint()));
    }
    if ((event.getModifiersEx() & InputEvent.BUTTON1_DOWN_MASK) == 0) {
      return;
    }
    tools.setStraightLine(isStraight(event));
    CityLocation at = tileAt(event.getPoint());
    tools.drawTo(at.getX(), at.getY());
  }

  void release(MouseEvent event) {
    // a query neither ends the stroke of the selected tool nor moves its cursor
    if (event.getButton() == MouseEvent.BUTTON3) {
      return;
    }
    tools.setStraightLine(isStraight(event));
    tools.finishDrawing();
  }

  /** Shows where the tool would be used at that pixel of the map. */
  void pointAt(Point pixel) {
    CityLocation at = tileAt(pixel);
    tools.showAt(at.getX(), at.getY());
  }

  CityLocation tileAt(Point pixel) {
    return map.getCityLocation(pixel.x, pixel.y);
  }

  private static boolean isStraight(MouseEvent event) {
    return (event.getModifiersEx() & InputEvent.CTRL_DOWN_MASK) != 0;
  }
}
