package micropolisj.presentation.client.maplook.motion;

import micropolisj.foundation.map.TileView;
import micropolisj.presentation.client.map.MapView;

/**
 * Tells whether the light of a fire reaches a view, so that the front end draws the flicker only
 * then, and no frame for a city without fire (AGENTS.md 6.8). It allocates nothing after its
 * construction.
 */
public final class FireWatch {
  /** A fire this many tiles outside the view still lights its edge. */
  private static final int REACH_TILES = (int) Math.ceil(FireLight.GLOW_TILES);

  private final TilesInView inView = new TilesInView();

  /** Checks whether a fire in {@code map} is in {@code view} or close enough to light it. */
  public boolean isLightingView(TileView map, MapView view) {
    inView.measure(map, view, REACH_TILES);
    for (int row = inView.getFirstRow(); row <= inView.getLastRow(); row++) {
      for (int column = inView.getFirstColumn(); column <= inView.getLastColumn(); column++) {
        if (FireLight.isFire(map.getTile(column, row))) {
          return true;
        }
      }
    }
    return false;
  }
}
