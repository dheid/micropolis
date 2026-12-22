package micropolisj.foundation.map;

import static micropolisj.foundation.map.TileConstants.HRAILROAD;
import static micropolisj.foundation.map.TileConstants.NUMBER_MASK;
import static micropolisj.foundation.map.TileConstants.TRAIN_STATION;
import static micropolisj.foundation.map.TileConstants.VRAILROAD;
import static micropolisj.foundation.map.TileConstants.isRailLine;
import static micropolisj.foundation.map.TileConstants.isRoadAny;
import static micropolisj.foundation.map.TileConstants.isWideRoad;

/**
 * What each tile is to a trip: a road, wide road or rail it can take, and the zone types whose
 * trips may end beside it. A table by tile number, because a change of a tile is checked often.
 */
public final class TripTiles {

  private static final int ROAD = 1;
  private static final int RAIL = 2;
  private static final int WIDE = 4;
  private static final int STATION = 8;

  /** The bit of the first zone type, the others follow. */
  private static final int FIRST_DESTINATION = 16;

  private static final int[] KINDS_BY_TILE = kinds();

  private TripTiles() {}

  private static int[] kinds() {
    int[] kinds = new int[Tiles.count()];
    for (int tile = 0; tile < kinds.length; tile++) {
      kinds[tile] =
          (isRoadAny(tile) ? ROAD : 0)
              | (isRailLine(tile) ? RAIL : 0)
              | (isWideRoad(tile) ? WIDE : 0)
              | (isTrainStation(tile) ? STATION : 0);
      int bit = FIRST_DESTINATION;
      for (ZoneType zoneType : ZoneType.values()) {
        kinds[tile] |= zoneType.isDestination(tile) ? bit : 0;
        bit <<= 1;
      }
    }
    return kinds;
  }

  /** Whether the tile is one of the 3 by 3 of a train station. */
  public static boolean isTrainStation(int tile) {
    return tile >= TRAIN_STATION - 4 && tile <= TRAIN_STATION + 4;
  }

  /** Whether road and rail cross on the tile. */
  public static boolean isLevelCrossing(int tile) {
    return tile == HRAILROAD || tile == VRAILROAD;
  }

  /** Whether the tile is a road or rail that a trip can take; the tile has no flag bits. */
  public static boolean isPassable(int tile) {
    return (kindsOf(tile) & (ROAD | RAIL)) != 0;
  }

  /**
   * Whether the new tile is something to a trip that the old one was not: a road, a wide road,
   * which is cheaper, a rail, a train station or a destination of a zone type. So a road turned
   * into a rail counts, another look of a road does not. A level crossing is a road and a rail.
   * Flag bits are ignored.
   */
  public static boolean isGain(int oldTile, int newTile) {
    return (kindsOf(newTile & NUMBER_MASK) & ~kindsOf(oldTile & NUMBER_MASK)) != 0;
  }

  /** Whether one of the two tiles is a road and the other is not; flag bits are ignored. */
  public static boolean isRoadChange(int oldTile, int newTile) {
    return ((kindsOf(oldTile & NUMBER_MASK) ^ kindsOf(newTile & NUMBER_MASK)) & ROAD) != 0;
  }

  private static int kindsOf(int tile) {
    return tile < KINDS_BY_TILE.length ? KINDS_BY_TILE[tile] : 0;
  }
}
