package micropolisj.gameplay.overlay;

import static micropolisj.foundation.map.TileConstants.HTRFBASE;
import static micropolisj.foundation.map.TileConstants.LTRFBASE;
import static micropolisj.foundation.map.TileConstants.getPollutionValue;
import static micropolisj.foundation.map.TileConstants.isWideRoad;

import lombok.RequiredArgsConstructor;
import micropolisj.foundation.view.OverlayView;

/**
 * The pollution of a busy wide road. The traffic of a normal road shows as tiles, which pollute;
 * the wide road has no tiles with traffic yet, so its pollution follows the density itself.
 */
@RequiredArgsConstructor
public final class WideRoadFumes {

  // the densities from which the map draws light and heavy traffic on a normal road
  private static final int LIGHT_TRAFFIC = 64;
  private static final int HEAVY_TRAFFIC = 192;

  // what the tiles of a normal road with that traffic emit
  private static final int LIGHT_POLLUTION = getPollutionValue(LTRFBASE);
  private static final int HEAVY_POLLUTION = getPollutionValue(HTRFBASE);

  private final OverlayView cars;

  /** What a tile emits in addition to its own pollution value, 0 for all but a wide road. */
  public int pollutionOf(int tile, int x, int y) {
    if (!isWideRoad(tile)) {
      return 0;
    }
    int density = cars.valueAt(x, y);
    if (density >= HEAVY_TRAFFIC) {
      return HEAVY_POLLUTION;
    }
    return density >= LIGHT_TRAFFIC ? LIGHT_POLLUTION : 0;
  }
}
