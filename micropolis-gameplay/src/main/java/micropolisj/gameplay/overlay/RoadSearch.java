package micropolisj.gameplay.overlay;

import lombok.Getter;
import micropolisj.foundation.map.TileConstants;
import micropolisj.foundation.map.TileView;
import micropolisj.foundation.map.ZonePerimeter;

/**
 * The breadth-first search along the roads around a station. Its arrays are made once for the size
 * of the map, so that a search allocates nothing. The result holds until the next search.
 */
public final class RoadSearch {

  /** The road tiles a station reaches, counted from the ones around it. */
  static final int MAX_STEPS = 32;

  /** North, east, south, west: the fixed order in which neighbors are visited. */
  private static final int[] DX = {0, 1, 0, -1};

  private static final int[] DY = {-1, 0, 1, 0};

  private final int width;

  /** Positions as {@code y * width + x}, with their depth and the search that visited them. */
  private final int[] queue;

  private final int[] depths;
  private final int[] visited;
  private int search;

  /** The number of road tiles the last search found. */
  @Getter private int count;

  public RoadSearch(int width, int height) {
    this.width = width;
    queue = new int[width * height];
    depths = new int[width * height];
    visited = new int[width * height];
  }

  /** Searches the roads that a station at the given position reaches, the closest first. */
  public void find(TileView tiles, int xpos, int ypos) {
    search++;
    count = 0;
    for (int i = 0; i < ZonePerimeter.SIZE; i++) {
      visit(tiles, xpos + ZonePerimeter.columnOffset(i), ypos + ZonePerimeter.rowOffset(i), 0);
    }
    for (int head = 0; head < count; head++) {
      int x = columnAt(head);
      int y = rowAt(head);
      int depth = depthAt(head);
      if (depth + 1 < MAX_STEPS) {
        for (int direction = 0; direction < DX.length; direction++) {
          visit(tiles, x + DX[direction], y + DY[direction], depth + 1);
        }
      }
    }
  }

  /** The column of the found road tile with the given index, below {@link #getCount()}. */
  public int columnAt(int index) {
    return queue[index] % width;
  }

  /** The row of the found road tile with the given index. */
  public int rowAt(int index) {
    return queue[index] / width;
  }

  /** The number of road tiles between the found tile and the ones around the station. */
  public int depthAt(int index) {
    return depths[queue[index]];
  }

  private void visit(TileView tiles, int x, int y, int depth) {
    if (!tiles.testBounds(x, y) || !TileConstants.isRoadAny(tiles.getTile(x, y))) {
      return;
    }
    int position = y * width + x;
    if (visited[position] == search) {
      return;
    }
    visited[position] = search;
    depths[position] = depth;
    queue[count] = position;
    count++;
  }
}
