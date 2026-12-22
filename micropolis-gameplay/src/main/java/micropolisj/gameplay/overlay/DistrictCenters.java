package micropolisj.gameplay.overlay;

import static micropolisj.foundation.map.TileConstants.isZoneCenter;

import micropolisj.gameplay.CityMap;

/**
 * The built-up districts of the city, each a small center of its own: the more zones and buildings
 * stand around a place, the closer it counts as to a center (#1398). The counts are made anew by
 * each search, so they are no state.
 */
final class DistrictCenters {

  /** The distance of a place without zones around it, as far as the city center counts. */
  private static final int FARTHEST = 32;

  /** How much closer each zone of the smoothed count brings a place. */
  private static final int DISTANCE_PER_ZONE = 5;

  /** More zones than this count the same, so that no district reaches the main center. */
  private static final int MOST_COUNTED_ZONES = 4;

  private final OverlayGrid counts;
  private final OverlayGrid smoothed;

  DistrictCenters(int width, int height) {
    counts = new OverlayGrid(width, height, OverlayGrid.EIGHTH);
    smoothed = new OverlayGrid(width, height, OverlayGrid.EIGHTH);
  }

  /** Counts the zones and buildings of each block of 8 x 8 tiles and smooths the counts once. */
  void find(CityMap map) {
    counts.clear();
    for (int x = 0; x < map.getWidth(); x++) {
      for (int y = 0; y < map.getHeight(); y++) {
        if (isZoneCenter(map.getTile(x, y))) {
          counts.add(x, y, 1);
        }
      }
    }
    Smoothing.average(counts, smoothed);
  }

  /**
   * The distance of a tile to the center of its district, in the units of the distance to the city
   * center, as of the last search.
   */
  int distanceAt(int x, int y) {
    return FARTHEST - DISTANCE_PER_ZONE * Math.min(smoothed.valueAt(x, y), MOST_COUNTED_ZONES);
  }
}
