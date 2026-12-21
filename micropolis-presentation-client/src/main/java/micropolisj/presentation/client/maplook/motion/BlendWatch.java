package micropolisj.presentation.client.maplook.motion;

import micropolisj.foundation.map.TileView;
import micropolisj.presentation.client.map.MapView;
import micropolisj.presentation.client.maplook.terrain.FrameBlend;

/**
 * Tells whether a tile that blends into the next image of its loop is in a view, so that the front
 * end draws the frames between two steps only then, and none for a view of houses (AGENTS.md 6.8).
 * It allocates nothing after its construction.
 */
public final class BlendWatch {
  private final TilesInView inView = new TilesInView();

  /** Checks whether {@code map} shows a tile that blends in {@code view}. */
  public boolean isBlendingInView(TileView map, MapView view) {
    inView.measure(map, view, 0);
    return inView.anyTile(map, FrameBlend::blends);
  }
}
