package micropolisj.presentation.window;

import java.awt.Point;
import java.awt.Rectangle;
import javax.swing.JScrollPane;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.setting.ZoomLevels;
import micropolisj.presentation.client.setting.GameOptions;
import micropolisj.presentation.client.setting.UserSettings;
import micropolisj.subsystem.render.MicropolisDrawingArea;

/** Zooms the map while the spot the player looks at stays in place. */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class ZoomController {
  private final MicropolisDrawingArea map;
  private final JScrollPane scroll;
  private final UserSettings settings;

  /** Zooms one level in (positive) or out (negative) around the middle of the view. */
  void step(int direction) {
    step(direction, viewCenter());
  }

  /** Like {@link #step(int)}, around the given point of the map; the new zoom is remembered. */
  void step(int direction, Point around) {
    int size = ZoomLevels.next(map.getTileWidth(), direction);
    zoom(size, around);
    GameOptions options = settings.getOptions();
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
