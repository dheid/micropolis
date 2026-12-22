package micropolisj.gameplay.persistence;

import static com.google.common.base.Preconditions.checkNotNull;
import static micropolisj.foundation.map.TileConstants.DIRT;
import static micropolisj.foundation.map.TileConstants.NUMBER_MASK;

import micropolisj.foundation.map.CityDimension;
import micropolisj.foundation.map.TileSpec;
import micropolisj.foundation.map.Tiles;

/**
 * Removes tiles from a loaded map that the game can never create, because the simulation relies on
 * them not being there: unknown tile numbers, and zones that stick out of the map.
 */
public final class MapSanitizer {

  private MapSanitizer() {}

  public static void sanitize(char[]... map) {
    for (int y = 0; y < map.length; y++) {
      for (int x = 0; x < map[y].length; x++) {
        TileSpec spec = Tiles.get(map[y][x] & NUMBER_MASK);
        if (spec == null
            || (spec.isZone() && !fitsOnMap(checkNotNull(spec.getBuildingSize()), map, x, y))) {
          map[y][x] = DIRT;
        }
      }
    }
  }

  /** A zone's tile is one column and one row inside of the building's top left corner. */
  private static boolean fitsOnMap(CityDimension size, char[][] map, int x, int y) {
    int left = x - 1;
    int top = y - 1;
    return left >= 0
        && top >= 0
        && left + size.width() <= map[y].length
        && top + size.height() <= map.length;
  }
}
