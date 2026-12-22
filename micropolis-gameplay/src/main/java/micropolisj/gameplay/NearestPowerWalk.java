package micropolisj.gameplay;

import static micropolisj.foundation.map.TileConstants.NUCLEAR;
import static micropolisj.foundation.map.TileConstants.POWERPLANT;
import static micropolisj.foundation.map.TileConstants.WIND_PLANT;
import static micropolisj.foundation.map.TileConstants.isConductive;

import java.util.List;
import micropolisj.foundation.map.CityLocation;

/**
 * Walks the grid breadth-first from all plants at once, so that a shortage of power darkens the
 * tiles farthest from a plant instead of those the line-by-line walk reaches last (#1315).
 */
final class NearestPowerWalk {
  /** Offsets of the neighbors to the north, east, south and west. */
  private static final int[] DX = {0, 1, 0, -1};

  private static final int[] DY = {-1, 0, 1, 0};

  private final CityMap map;

  /**
   * The tiles reached, as {@code y * width + x}, in the order the walk reached them. A tile is
   * reached once, so a queue of the size of the map suffices; made once, because the scan runs
   * every week.
   */
  private final int[] queue;

  NearestPowerWalk(CityMap map) {
    this.map = map;
    queue = new int[map.getHeight() * map.getWidth()];
  }

  /**
   * Powers the listed plants in order and then the tiles around them, nearest first, each tile
   * using one unit of the capacity. The plants it starts leave the list and lose their mark in
   * {@code listed}, as they do in the walk line by line.
   *
   * @return the capacity left, negative if it ran out
   */
  int walk(List<CityLocation> plants, boolean[][] listed, boolean[][] powered, int capacity) {
    int left = capacity;
    int tail = 0;
    while (!plants.isEmpty() && left > 0) {
      CityLocation plant = plants.removeFirst();
      listed[plant.getY()][plant.getX()] = false;
      if (!powered[plant.getY()][plant.getX()]) {
        left--;
        powered[plant.getY()][plant.getX()] = true;
        queue[tail] = plant.getY() * map.getWidth() + plant.getX();
        tail++;
      }
    }
    if (!plants.isEmpty()) {
      return -1;
    }
    return spread(powered, tail, left);
  }

  private int spread(boolean[][] powered, int reached, int capacity) {
    int left = capacity;
    int tail = reached;
    for (int head = 0; head < tail; head++) {
      int x = queue[head] % map.getWidth();
      int y = queue[head] / map.getWidth();
      for (int dir = 0; dir < DX.length; dir++) {
        int neighborX = x + DX[dir];
        int neighborY = y + DY[dir];
        if (needsPower(powered, neighborX, neighborY)) {
          if (left == 0) {
            return -1;
          }
          left--;
          powered[neighborY][neighborX] = true;
          queue[tail] = neighborY * map.getWidth() + neighborX;
          tail++;
        }
      }
    }
    return left;
  }

  /** Whether the tile there conducts and has not been reached yet. */
  boolean needsPower(boolean[][] powered, int x, int y) {
    if (!map.testBounds(x, y)) {
      return false;
    }
    char tile = map.getTile(x, y);
    return isConductive(tile)
        && tile != NUCLEAR
        && tile != POWERPLANT
        && tile != WIND_PLANT
        && !powered[y][x];
  }
}
