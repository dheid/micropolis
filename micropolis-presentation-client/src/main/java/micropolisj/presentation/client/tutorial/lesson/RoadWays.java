package micropolisj.presentation.client.tutorial.lesson;

import static micropolisj.foundation.map.TileConstants.isRoadAny;

import java.util.ArrayDeque;
import java.util.BitSet;
import java.util.Deque;
import java.util.List;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.TileView;
import micropolisj.foundation.map.ZonePerimeter;

/**
 * The road tiles that are reached from some zones along roads alone, because trips start on a road
 * beside a zone and use rails only between stations.
 */
final class RoadWays {
  private static final int[] COLUMNS = {0, 1, 0, -1};
  private static final int[] ROWS = {-1, 0, 1, 0};

  private final TileView tiles;
  private final BitSet reached = new BitSet();
  private final Deque<CityLocation> open = new ArrayDeque<>();

  /** Follows the roads beside the zones at {@code centers} to their ends. */
  RoadWays(TileView tiles, List<CityLocation> centers) {
    this.tiles = tiles;
    for (CityLocation center : centers) {
      for (int place = 0; place < ZonePerimeter.SIZE; place++) {
        enter(
            center.getX() + ZonePerimeter.columnOffset(place),
            center.getY() + ZonePerimeter.rowOffset(place));
      }
    }
    while (!open.isEmpty()) {
      CityLocation road = open.pop();
      for (int way = 0; way < COLUMNS.length; way++) {
        enter(road.getX() + COLUMNS[way], road.getY() + ROWS[way]);
      }
    }
  }

  /** Whether one of the roads lies beside the zone at {@code center}. */
  boolean lieBeside(CityLocation center) {
    for (int place = 0; place < ZonePerimeter.SIZE; place++) {
      int x = center.getX() + ZonePerimeter.columnOffset(place);
      int y = center.getY() + ZonePerimeter.rowOffset(place);
      if (isOnMap(x, y) && reached.get(indexOf(x, y))) {
        return true;
      }
    }
    return false;
  }

  private void enter(int x, int y) {
    if (isOnMap(x, y) && isRoadAny(tiles.getTile(x, y)) && !reached.get(indexOf(x, y))) {
      reached.set(indexOf(x, y));
      open.push(new CityLocation(x, y));
    }
  }

  private boolean isOnMap(int x, int y) {
    return x >= 0 && y >= 0 && x < tiles.getWidth() && y < tiles.getHeight();
  }

  private int indexOf(int x, int y) {
    return y * tiles.getWidth() + x;
  }
}
