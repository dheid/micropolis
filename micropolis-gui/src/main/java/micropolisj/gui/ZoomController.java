package micropolisj.gui;

import java.awt.Point;
import java.awt.Rectangle;
import javax.swing.JScrollPane;
import micropolisj.gui.render.MicropolisDrawingArea;
import micropolisj.gui.setting.GameOptions;
import micropolisj.gui.setting.UserSettings;

/** Zooms the map while the spot the player looks at stays in place. */
final class ZoomController {
  private final MicropolisDrawingArea map;
  private final JScrollPane scroll;
  private final UserSettings settings;

  ZoomController(MicropolisDrawingArea map, JScrollPane scroll, UserSettings settings) {
    this.map = map;
    this.scroll = scroll;
    this.settings = settings;
  }

  /** Zooms one level in (positive) or out (negative) around the middle of the view. */
  void step(int direction) {
    step(direction, viewCenter());
  }

  /** Like {@link #step(int)}, around the given point of the map; the new zoom is remembered. */
  void step(int direction, Point around) {
    int size = MicropolisDrawingArea.nextZoomSize(map.getTileWidth(), direction);
    zoom(size, around);
    GameOptions options = settings.options();
    settings.setOptions(options.withDifficultyAndZoom(options.difficulty(), size));
    settings.store();
  }

  void zoomTo(int size) {
    zoom(size, viewCenter());
  }

  private Point viewCenter() {
    Rectangle view = scroll.getViewport().getViewRect();
    return new Point(view.x + view.width / 2, view.y + view.height / 2);
  }

  private void zoom(int size, Point around) {
    int oldSize = map.getTileWidth();
    if (oldSize == size) {
      return;
    }
    double factor = (double) size / oldSize;
    Point position = scroll.getViewport().getViewPosition();
    int x = (int) Math.round(around.x * factor - (around.x - position.x));
    int y = (int) Math.round(around.y * factor - (around.y - position.y));
    map.selectTileSize(size);
    scroll.validate();
    scroll.getViewport().setViewPosition(new Point(x, y));
  }
}
