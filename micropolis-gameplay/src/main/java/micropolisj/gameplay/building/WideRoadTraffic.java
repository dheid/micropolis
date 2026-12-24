package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.WIDE_HEAVY_TRAFFIC;
import static micropolisj.foundation.map.TileConstants.WIDE_LIGHT_TRAFFIC;
import static micropolisj.foundation.map.TileConstants.WIDE_ROADS;
import static micropolisj.foundation.map.TileConstants.neutralizeRoad;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/** Which tile a wide road shows for its traffic: none, light or heavy, as on a normal road. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class WideRoadTraffic {
  /** The density from which a road shows light traffic. */
  static final int LIGHT = 64;

  /** The density from which a road shows heavy traffic. */
  static final int HEAVY = 192;

  /**
   * The tile that the wide road {@code tile} shows with this density: the same shape, with the
   * first image of its loop of cars if there are any.
   */
  static char shownAt(int tile, int density) {
    return (char) (neutralizeRoad(tile) - WIDE_ROADS + firstTileAt(density));
  }

  private static int firstTileAt(int density) {
    if (density < LIGHT) {
      return WIDE_ROADS;
    }
    return density < HEAVY ? WIDE_LIGHT_TRAFFIC : WIDE_HEAVY_TRAFFIC;
  }
}
