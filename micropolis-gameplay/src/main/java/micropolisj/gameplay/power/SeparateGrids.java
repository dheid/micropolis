package micropolisj.gameplay.power;

import static micropolisj.foundation.map.TileConstants.isConductive;

import java.util.List;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.TileView;

/**
 * Splits the listed plants by the grid they are connected to, so that each grid can live on its own
 * plants (rule {@code SEPARATE_POWER_GRIDS}).
 */
public final class SeparateGrids {
  /** Offsets of the neighbors to the north, east, south and west. */
  private static final int[] DX = {0, 1, 0, -1};

  private static final int[] DY = {-1, 0, 1, 0};

  private final TileView map;

  /** The number of the last flood that reached a tile, so that no flood has to clear it. */
  private final int[] reached;

  /** The tiles of the flood still to follow, as {@code y * width + x}; made once, as above. */
  private final int[] queue;

  private int stamp;

  public SeparateGrids(TileView map) {
    this.map = map;
    reached = new int[map.getHeight() * map.getWidth()];
    queue = new int[reached.length];
  }

  /**
   * Moves all plants of one grid, the grid of the first listed plant, from {@code plants} to {@code
   * grid}. A listed place that is no plant any more is taken off the list and loses its mark.
   *
   * @return the capacity of the moved plants
   */
  public int takeFirstGrid(List<CityLocation> plants, boolean[][] listed, List<CityLocation> grid) {
    grid.clear();
    stamp++;
    int capacity = 0;
    int index = 0;
    while (index < plants.size()) {
      CityLocation plant = plants.get(index);
      int supply = PlantCount.capacityOf(map.getTile(plant.getX(), plant.getY()));
      if (supply == 0) {
        listed[plant.getY()][plant.getX()] = false;
        plants.remove(index);
        continue;
      }
      if (grid.isEmpty()) {
        flood(plant.getX(), plant.getY());
      }
      if (reached[plant.getY() * map.getWidth() + plant.getX()] == stamp) {
        capacity += supply;
        grid.add(plants.remove(index));
      } else {
        index++;
      }
    }
    return capacity;
  }

  private void flood(int startX, int startY) {
    queue[0] = startY * map.getWidth() + startX;
    reached[queue[0]] = stamp;
    int tail = 1;
    for (int head = 0; head < tail; head++) {
      int x = queue[head] % map.getWidth();
      int y = queue[head] / map.getWidth();
      for (int dir = 0; dir < DX.length; dir++) {
        if (isUnreachedLine(x + DX[dir], y + DY[dir])) {
          int place = (y + DY[dir]) * map.getWidth() + x + DX[dir];
          reached[place] = stamp;
          queue[tail] = place;
          tail++;
        }
      }
    }
  }

  private boolean isUnreachedLine(int x, int y) {
    return map.testBounds(x, y)
        && reached[y * map.getWidth() + x] != stamp
        && isConductive(map.getTile(x, y));
  }
}
