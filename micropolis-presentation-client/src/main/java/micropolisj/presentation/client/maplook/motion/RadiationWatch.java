package micropolisj.presentation.client.maplook.motion;

import micropolisj.foundation.map.TileView;
import micropolisj.presentation.client.map.MapView;

/**
 * Tells whether the glow of a radioactive tile reaches a view, so that the front end pulses it only
 * then, and no frame for a city without radiation (AGENTS.md 6.8). It allocates nothing after its
 * construction.
 */
public final class RadiationWatch {
  /** A tile this many tiles outside the view still glows into its edge. */
  private static final int REACH_TILES = (int) Math.ceil(RadiationGlow.GLOW_TILES);

  private final TilesInView inView = new TilesInView();

  /**
   * Checks whether a radioactive tile of {@code map} is in {@code view} or close enough to glow in.
   */
  public boolean isGlowingInView(TileView map, MapView view) {
    inView.measure(map, view, REACH_TILES);
    return inView.anyTile(map, RadiationGlow::isRadioactive);
  }
}
