package micropolisj.foundation.map;

import static micropolisj.foundation.map.TileConstants.NUMBER_MASK;
import static micropolisj.foundation.map.TileConstants.isRailLine;
import static micropolisj.foundation.map.TileConstants.isRoad;
import static micropolisj.foundation.map.TileConstants.isWideRoad;

/**
 * What each tile is to a trip: a road, wide road or rail it can take, and the zone types whose
 * trips may end beside it. A table by tile number, because a change of a tile is checked often.
 */
public final class TripTiles {

  private static final int ROAD = 1;
  private static final int RAIL = 2;
  private static final int WIDE = 4;

  /** The bit of the first zone type, the others follow. */
  private static final int FIRST_DESTINATION = 8;

  private static final int[] KINDS_BY_TILE = kinds();

  private TripTiles() {}

  private static int[] kinds() {
    int[] kinds = new int[Tiles.count()];
    for (int tile = 0; tile < kinds.length; tile++) {
      kinds[tile] =
          (isRoad(tile) ? ROAD : 0) | (isRailLine(tile) ? RAIL : 0) | (isWideRoad(tile) ? WIDE : 0);
      int bit = FIRST_DESTINATION;
      for (ZoneType zoneType : ZoneType.values()) {
        kinds[tile] |= zoneType.isDestination(tile) ? bit : 0;
        bit <<= 1;
      }
    }
    return kinds;
  }

  /** Whether the tile is a road or rail that a trip can take; the tile has no flag bits. */
  public static boolean isPassable(int tile) {
    return (kindsOf(tile) & (ROAD | RAIL)) != 0;
  }

  /**
   * Whether the new tile is something to a trip that the old one was not: a road, a wide road,
   * which is cheaper, a rail or a destination of a zone type. So a road turned into a rail counts,
   * another look of a road does not. Flag bits are ignored.
   */
  public static boolean isGain(int oldTile, int newTile) {
    return (kindsOf(newTile & NUMBER_MASK) & ~kindsOf(oldTile & NUMBER_MASK)) != 0;
  }

  private static int kindsOf(int tile) {
    return tile < KINDS_BY_TILE.length ? KINDS_BY_TILE[tile] : 0;
  }
}
