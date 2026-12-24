package micropolisj.presentation.client.ambience;

import java.util.Optional;
import java.util.function.IntPredicate;
import java.util.random.RandomGenerator;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.CityRect;
import micropolisj.foundation.map.TileConstants;
import micropolisj.foundation.map.TileView;

/**
 * The roads of a part of the map: how much traffic they carry and where. Parts may reach beyond the
 * map, of which only the tiles on it count. A tile is also named by its number, its column plus its
 * row times the width of the map.
 */
final class Roads {
  /** The roads that meet at a crossing. */
  private static final int CROSSING_ARMS = 3;

  private static final int DENSE_LOAD = 2;

  private Roads() {}

  /** The traffic per tile of the part: 1 for a tile with light traffic, 2 for a dense one. */
  static int load(TileView tiles, CityRect part) {
    int load = 0;
    for (int y = Math.max(0, part.getY()); y < bottomOf(tiles, part); y++) {
      for (int x = Math.max(0, part.getX()); x < rightOf(tiles, part); x++) {
        load += loadOf(tiles.getTile(x, y));
      }
    }
    return load;
  }

  /** How many tiles of the part are on the map. */
  static int area(TileView tiles, CityRect part) {
    return Math.max(0, rightOf(tiles, part) - Math.max(0, part.getX()))
        * Math.max(0, bottomOf(tiles, part) - Math.max(0, part.getY()));
  }

  static boolean hasTraffic(TileView tiles, int tile) {
    return loadOf(tiles.getTile(tile % tiles.getWidth(), tile / tiles.getWidth())) > 0;
  }

  /** Whether there is dense traffic where roads meet; wide roads are no crossings. */
  static boolean isJammedCrossing(TileView tiles, int tile) {
    int x = tile % tiles.getWidth();
    int y = tile / tiles.getWidth();
    int here = tiles.getTile(x, y);
    // the cheap checks first, as this is asked of every tile in view
    if (loadOf(here) != DENSE_LOAD || TileConstants.isWideRoad(here)) {
      return false;
    }
    int arms = 0;
    arms += isRoad(tiles, x - 1, y) ? 1 : 0;
    arms += isRoad(tiles, x + 1, y) ? 1 : 0;
    arms += isRoad(tiles, x, y - 1) ? 1 : 0;
    arms += isRoad(tiles, x, y + 1) ? 1 : 0;
    return arms >= CROSSING_ARMS;
  }

  /** Whether the road at a place goes on to the left or to the right. */
  static boolean runsAcross(TileView tiles, CityLocation place) {
    return isRoad(tiles, place.getX() - 1, place.getY())
        || isRoad(tiles, place.getX() + 1, place.getY());
  }

  /** Any tile of the part that passes the test, each one as likely as the others. */
  static Optional<CityLocation> anyPlace(
      TileView tiles, CityRect part, IntPredicate test, RandomGenerator random) {
    int found = 0;
    int chosen = 0;
    for (int y = Math.max(0, part.getY()); y < bottomOf(tiles, part); y++) {
      for (int x = Math.max(0, part.getX()); x < rightOf(tiles, part); x++) {
        int tile = y * tiles.getWidth() + x;
        // every further tile takes the place of the one before with the chance that keeps it fair
        if (test.test(tile)) {
          found++;
          if (random.nextInt(found) == 0) {
            chosen = tile;
          }
        }
      }
    }
    return found == 0
        ? Optional.empty()
        : Optional.of(new CityLocation(chosen % tiles.getWidth(), chosen / tiles.getWidth()));
  }

  private static int rightOf(TileView tiles, CityRect part) {
    return Math.min(tiles.getWidth(), part.getX() + part.getWidth());
  }

  private static int bottomOf(TileView tiles, CityRect part) {
    return Math.min(tiles.getHeight(), part.getY() + part.getHeight());
  }

  private static boolean isRoad(TileView tiles, int x, int y) {
    return tiles.testBounds(x, y) && TileConstants.isRoadAny(tiles.getTile(x, y));
  }

  private static int loadOf(int tile) {
    if (!TileConstants.isRoadAny(tile)) {
      return 0;
    }
    return switch (TileGroup.fromTile(tile)) {
      case LIGHT_TRAFFIC -> 1;
      case DENSE_TRAFFIC -> DENSE_LOAD;
      default -> 0;
    };
  }
}
