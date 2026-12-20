package micropolisj.gameplay.overlay;

import micropolisj.foundation.map.TileConstants;
import micropolisj.foundation.map.ZonePerimeter;
import micropolisj.gameplay.CityMap;

/**
 * The breadth-first search along the roads around a station. Its arrays are made once for the size
 * of the map, so that a search allocates nothing.
 */
final class RoadReach {

  /** The road tiles a station reaches, counted from the ones around it. */
  private static final int MAX_STEPS = 32;

  /** North, east, south, west: the fixed order in which neighbors are visited. */
  private static final int[] DX = {0, 1, 0, -1};

  private static final int[] DY = {-1, 0, 1, 0};

  private final int width;

  /** Positions as {@code y * width + x}, with their depth and the search that visited them. */
  private final int[] queue;

  private final int[] depths;
  private final int[] visited;
  private int search;
  private int queued;

  RoadReach(int width, int height) {
    this.width = width;
    queue = new int[width * height];
    depths = new int[width * height];
    visited = new int[width * height];
  }

  /**
   * Gives each cell of the target the strength of the closest road tile in it that the station at
   * the given position reaches, falling with the distance, and the cell of the station its full
   * strength. A larger value in a cell stays.
   */
  void spread(CityMap map, int xpos, int ypos, int strength, OverlayGrid target) {
    search++;
    queued = 0;
    raise(target, xpos, ypos, strength);
    for (int i = 0; i < ZonePerimeter.SIZE; i++) {
      visit(map, xpos + ZonePerimeter.columnOffset(i), ypos + ZonePerimeter.rowOffset(i), 0);
    }
    for (int head = 0; head < queued; head++) {
      int position = queue[head];
      int x = position % width;
      int y = position / width;
      int depth = depths[position];
      raise(target, x, y, strength * (MAX_STEPS - depth) / MAX_STEPS);
      if (depth + 1 < MAX_STEPS) {
        for (int direction = 0; direction < DX.length; direction++) {
          visit(map, x + DX[direction], y + DY[direction], depth + 1);
        }
      }
    }
  }

  private void visit(CityMap map, int x, int y, int depth) {
    if (!map.testBounds(x, y) || !TileConstants.isRoadAny(map.getTile(x, y))) {
      return;
    }
    int position = y * width + x;
    if (visited[position] == search) {
      return;
    }
    visited[position] = search;
    depths[position] = depth;
    queue[queued] = position;
    queued++;
  }

  private static void raise(OverlayGrid target, int x, int y, int value) {
    if (value > target.valueAt(x, y)) {
      target.setValue(x, y, value);
    }
  }
}
