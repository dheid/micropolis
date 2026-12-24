package micropolisj.foundation.map;

import static micropolisj.foundation.map.TileConstants.LAST_WIDE_ROAD;
import static micropolisj.foundation.map.TileConstants.LAST_WIDE_TRAFFIC;
import static micropolisj.foundation.map.TileConstants.TRAFFIC_SHAPE_MASK;
import static micropolisj.foundation.map.TileConstants.WIDE_LIGHT_TRAFFIC;
import static micropolisj.foundation.map.TileConstants.WIDE_ROADS;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * The numbers of the wide road: its shapes, and then 16 for each image of its cars, of which each
 * shape takes one.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class WideRoadTiles {

  /** Whether the tile is a wide road, with cars or without. */
  static boolean contain(int tile) {
    return (tile >= WIDE_ROADS && tile <= LAST_WIDE_ROAD) || haveCars(tile);
  }

  /** Whether the tile is a wide road with light or heavy traffic. */
  private static boolean haveCars(int tile) {
    return tile >= WIDE_LIGHT_TRAFFIC
        && tile <= LAST_WIDE_TRAFFIC
        && shapeOf(tile) <= LAST_WIDE_ROAD - WIDE_ROADS;
  }

  /** The wide road of the same shape as one with cars, any other tile as it is. */
  static char withoutCars(int tile) {
    return (char) (haveCars(tile) ? shapeOf(tile) + WIDE_ROADS : tile);
  }

  private static int shapeOf(int tile) {
    return tile - WIDE_LIGHT_TRAFFIC & TRAFFIC_SHAPE_MASK;
  }
}
