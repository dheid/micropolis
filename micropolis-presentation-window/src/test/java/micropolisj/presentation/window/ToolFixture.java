package micropolisj.presentation.window;

import java.util.Random;
import java.util.Set;
import lombok.Getter;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.timing.FakeScheduler;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.chalk.ChalkBoard;
import micropolisj.presentation.client.chalk.ChalkPen;
import micropolisj.presentation.client.map.DragPan;
import micropolisj.presentation.client.map.MapCursor;
import micropolisj.presentation.client.map.MapPointer;
import micropolisj.presentation.client.map.MapToolLayer;
import micropolisj.presentation.client.map.MapView;
import micropolisj.presentation.client.map.PointerAt;
import micropolisj.presentation.client.map.PointerButton;
import micropolisj.presentation.client.map.ToolMark;
import micropolisj.presentation.client.pie.PieMenu;
import micropolisj.presentation.client.prompt.DemolitionWarning;
import micropolisj.presentation.client.tool.ToolController;
import micropolisj.presentation.client.tool.ToolOutcome;

/** A tool controller on a map, driven with the pointer or with the keys. */
@Getter
class ToolFixture {
  private static final int TILE = 16;

  private final City city = new City(new Random(1));
  private final MapView view =
      new MapView(city.getCityMap().getWidth(), city.getCityMap().getHeight(), TILE);
  private final MapToolLayer layer = new MapToolLayer();
  private final RecordingToolFeedback feedback = new RecordingToolFeedback();
  private final ToolOutcome outcome =
      new ToolOutcome(
          city::getToolTarget,
          city::getCityMap,
          feedback,
          line -> {},
          stroke -> new DemolitionWarning(0, /* undoable= */ false),
          move -> {});
  private final ToolController tools =
      new ToolController(layer, city::getToolTarget, outcome, new ChalkPen(new ChalkBoard()));
  private final MapPointer strokes =
      new MapPointer(
          view,
          tools,
          new MapCursor(view, tools),
          new DragPan(view, () -> false),
          layer::hideCursor,
          new PieMenu(view, new FakeScheduler(), () -> false, tool -> true, tool -> {}));

  /** The pointer over the middle of the tile in column and row {@code x}. */
  static PointerAt pointerAt(int x, boolean control) {
    int pixel = x * TILE + 1;
    return new PointerAt(pixel, pixel, control);
  }

  void press(PointerButton button, int x) {
    strokes.press(button, pointerAt(x, /* control= */ false));
  }

  void drag(PointerButton button, int x) {
    strokes.drag(Set.of(button), pointerAt(x, /* control= */ false));
  }

  void click(PointerButton button) {
    press(button, 10);
    strokes.release(button, pointerAt(10, /* control= */ false));
  }

  /** Whether the cursor crosses out the tile. */
  boolean crossesOut(int x, int y) {
    return layer
        .getCursor()
        .map(ToolMark::blocked)
        .orElse(Set.of())
        .contains(new CityLocation(x, y));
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
