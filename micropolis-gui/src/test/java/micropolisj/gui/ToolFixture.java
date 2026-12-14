package micropolisj.gui;

import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import java.util.Random;
import lombok.Getter;
import micropolisj.engine.Micropolis;
import micropolisj.gui.render.MicropolisDrawingArea;
import micropolisj.testing.CityPanels;

/** A tool controller on a map, driven with the mouse or with the keys. */
@Getter
class ToolFixture {
  private final Micropolis city = new Micropolis(new Random(1));
  private final MicropolisDrawingArea map = CityPanels.drawingArea(city);
  private final RecordingToolFeedback feedback = new RecordingToolFeedback();
  private final ToolController tools =
      new ToolController(map, city::getToolTarget, city::getCityMap, feedback);
  private final MouseStrokes strokes = new MouseStrokes(map, tools);

  MouseEvent mouse(int id, int button, int x) {
    int modifiers = button == MouseEvent.BUTTON1 ? InputEvent.BUTTON1_DOWN_MASK : 0;
    int pixel = x * map.getTileWidth() + 1;
    return new MouseEvent(map, id, 0L, modifiers, pixel, pixel, 1, false, button);
  }

  void click(int button) {
    strokes.press(mouse(MouseEvent.MOUSE_PRESSED, button, 10));
    strokes.release(mouse(MouseEvent.MOUSE_RELEASED, button, 10));
  }

  void flatLand() {
    for (int x = 0; x < city.getCityMap().getWidth(); x++) {
      for (int y = 0; y < city.getCityMap().getHeight(); y++) {
        city.getCityMap().setTile(x, y, (char) 0);
      }
    }
    city.getBudget().setTotalFunds(1_000_000);
  }
}
