package micropolisj.presentation.window;

import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import java.util.Random;
import lombok.Getter;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.tool.ToolController;
import micropolisj.presentation.client.tool.ToolOutcome;
import micropolisj.subsystem.render.MicropolisDrawingArea;
import micropolisj.testing.CityMaps;

/** A tool controller on a map, driven with the mouse or with the keys. */
@Getter
class ToolFixture {
  private final City city = new City(new Random(1));
  private final MicropolisDrawingArea map = CityMaps.drawingArea(city);
  private final RecordingToolFeedback feedback = new RecordingToolFeedback();
  private final ToolOutcome outcome =
      new ToolOutcome(city::getToolTarget, city::getCityMap, feedback);
  private final ToolController tools =
      new ToolController(new DrawingAreaToolView(map), city::getToolTarget, outcome);
  private final MouseStrokes strokes = new MouseStrokes(map, tools);

  MouseEvent mouse(int id, int button, int x) {
    int modifiers = button == MouseEvent.NOBUTTON ? 0 : InputEvent.getMaskForButton(button);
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
