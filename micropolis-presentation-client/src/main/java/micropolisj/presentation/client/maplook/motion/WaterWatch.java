package micropolisj.presentation.client.maplook.motion;

import micropolisj.foundation.map.TileView;
import micropolisj.presentation.client.map.MapView;
import micropolisj.presentation.client.maplook.light.WaterMirror;

/**
 * Tells whether open water is in a view, so that the front end runs the waver of the reflection
 * only then, and no frame for a view of land (AGENTS.md 6.8). It allocates nothing after its
 * construction.
 */
public final class WaterWatch {
  private final TilesInView inView = new TilesInView();

  /** Checks whether {@code map} shows open water in {@code view}. */
  public boolean isWaterInView(TileView map, MapView view) {
    inView.measure(map, view, 0);
    return inView.anyTile(map, cell -> WaterMirror.maskOf(cell) != 0);
  }
}
