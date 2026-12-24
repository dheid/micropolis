package micropolisj.presentation.client.district;

import static com.google.common.base.Preconditions.checkArgument;
import static micropolisj.foundation.map.TileConstants.isOverWater;
import static micropolisj.foundation.map.TileConstants.isRailAny;
import static micropolisj.foundation.map.TileConstants.isWater;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.Accessors;
import micropolisj.foundation.map.TileView;

/**
 * The districts of a map as it was when they were computed: areas of at least {@value #LEAST_TILES}
 * tiles of land whose tiles touch at their sides.
 *
 * <p>Water and rail lines are borders: everything built over water (road bridges, open or closed,
 * power lines and rails under water) and every rail tile, a level crossing or a rail under a power
 * line too. All else is land, roads and flooded tiles included, because a flood recedes.
 */
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public final class Districts {

  private static final int LEAST_TILES = 64;

  /** Width of the divided map in tiles. */
  @Getter
  @Accessors(fluent = true)
  private final int width;

  /** Height of the divided map in tiles. */
  @Getter
  @Accessors(fluent = true)
  private final int height;

  private final int[] numbers;

  /** How many districts there are; they are numbered from 1 to this. */
  @Getter
  @Accessors(fluent = true)
  private final int count;

  /** The districts of the map, numbered in the order in which its rows meet them from the top. */
  public static Districts divide(TileView map) {
    int width = map.getWidth();
    int height = map.getHeight();
    boolean[] done = new boolean[width * height];
    for (int tile = 0; tile < done.length; tile++) {
      done[tile] = isBorder(map.getTile(tile % width, tile / width));
    }
    int[] numbers = new int[done.length];
    int[] region = new int[done.length];
    int count = 0;
    for (int start = 0; start < done.length; start++) {
      if (!done[start]) {
        int size = fill(start, done, region, width);
        if (size >= LEAST_TILES) {
          count++;
          for (int i = 0; i < size; i++) {
            numbers[region[i]] = count;
          }
        }
      }
    }
    return new Districts(width, height, numbers, count);
  }

  /** The number of the district of the tile, 0 for a border and for land that is too small. */
  public int districtAt(int x, int y) {
    checkArgument(x >= 0 && x < width && y >= 0 && y < height, "No tile at %s, %s", x, y);
    return numbers[y * width + x];
  }

  private static boolean isBorder(char tile) {
    return isWater(tile) || isRailAny(tile) || isOverWater(tile);
  }

  /** Collects the land connected to the start into the region, which also is the queue. */
  private static int fill(int start, boolean[] done, int[] region, int width) {
    done[start] = true;
    region[0] = start;
    int size = 1;
    for (int next = 0; next < size; next++) {
      int tile = region[next];
      int column = tile % width;
      if (column > 0) {
        size = add(tile - 1, done, region, size);
      }
      if (column < width - 1) {
        size = add(tile + 1, done, region, size);
      }
      if (tile >= width) {
        size = add(tile - width, done, region, size);
      }
      if (tile + width < done.length) {
        size = add(tile + width, done, region, size);
      }
    }
    return size;
  }

  private static int add(int tile, boolean[] done, int[] region, int size) {
    if (done[tile]) {
      return size;
    }
    done[tile] = true;
    region[size] = tile;
    return size + 1;
  }
}
