package micropolisj.presentation.client.maplook.zone;

import static com.google.common.base.Preconditions.checkNotNull;

import java.util.function.Supplier;
import micropolisj.foundation.map.TileView;
import micropolisj.presentation.client.map.MapView;

/**
 * Notices the zones in view that grew or declined, which the map answers with sparkles and a ding.
 * It is told which tile changed ({@link #tileChanged}) and compares it with the tile it remembers,
 * so that it never asks the engine and changes nothing in the city. It also remembers the highest
 * step each zone has had since the city was opened, because a zone that goes up and down between
 * two steps would otherwise be rewarded again and again. Loading or switching the city is no
 * growth: {@link #restart} remembers the new tiles. A zone that is gone is forgotten.
 */
public final class GrowthWatch {
  /** The tiles around a zone that are still counted as in view, because the zone is 3 wide. */
  private static final int MARGIN_TILES = 2;

  private final Supplier<? extends TileView> tiles;
  private final MapView view;
  private char[] remembered = new char[0];
  private int[] highest = new int[0];
  private int columns;

  public GrowthWatch(Supplier<? extends TileView> tiles, MapView view) {
    this.tiles = checkNotNull(tiles);
    this.view = checkNotNull(view);
    restart();
  }

  /** Remembers the tiles of the city as they are now. */
  public void restart() {
    TileView map = tiles.get();
    columns = map.getWidth();
    if (remembered.length != columns * map.getHeight()) {
      remembered = new char[columns * map.getHeight()];
      highest = new int[remembered.length];
    }
    for (int y = 0; y < map.getHeight(); y++) {
      for (int x = 0; x < columns; x++) {
        remembered[y * columns + x] = map.getTile(x, y);
        highest[y * columns + x] = ZoneLevels.levelOf(map.getTile(x, y));
      }
    }
  }

  /**
   * Tells that the tile at {@code x} and {@code y} changed, and answers what that means for the
   * zone whose center it is; {@link ZoneStep#SAME} for every zone out of view.
   */
  public ZoneStep tileChanged(int x, int y) {
    TileView map = tiles.get();
    if (!map.testBounds(x, y) || map.getWidth() != columns) {
      return ZoneStep.SAME;
    }
    int place = y * columns + x;
    char before = remembered[place];
    char after = map.getTile(x, y);
    if (before == after) {
      return ZoneStep.SAME;
    }
    remembered[place] = after;
    ZoneStep step = stepOf(place, before, after);
    return isInView(x, y) ? step : ZoneStep.SAME;
  }

  private ZoneStep stepOf(int place, char before, char after) {
    int level = ZoneLevels.levelOf(after);
    // a zone that is new or gone starts its count anew
    if (level == ZoneLevels.NO_LEVEL || ZoneLevels.levelOf(before) == ZoneLevels.NO_LEVEL) {
      highest[place] = level;
      return ZoneStep.SAME;
    }
    ZoneChange change = ZoneLevels.changeBetween(before, after);
    if (change != ZoneChange.GREW) {
      return change == ZoneChange.DECLINED ? ZoneStep.DECLINED : ZoneStep.SAME;
    }
    if (level <= highest[place]) {
      return ZoneStep.GREW;
    }
    highest[place] = level;
    return ZoneStep.GREW_HIGHER;
  }

  private boolean isInView(int x, int y) {
    float size = view.getTileSize();
    float left = x * size - view.getOriginX();
    float top = y * size - view.getOriginY();
    float margin = MARGIN_TILES * size;
    return left >= -margin
        && top >= -margin
        && left <= view.getWidth() + margin
        && top <= view.getHeight() + margin;
  }
}
