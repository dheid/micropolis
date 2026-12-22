package micropolisj.presentation.client.maplook.terrain;

import micropolisj.foundation.map.TileConstants;
import micropolisj.presentation.client.maplook.WaterShimmer;

/**
 * Where surf breaks in the modern mode: on the shore tiles, which hold water and land, a thin line
 * of foam lies on the water along the land. The tile shader finds the border from the colors of the
 * atlas and lets the foam swell and ebb by the same phase as the shimmer of the water (one cycle of
 * {@link WaterShimmer#CYCLE_LOOPS} steps of the tile loops), so that no timer is added; this class
 * holds the decisions and numbers.
 */
public final class Surf {
  /** The surface of a shore tile, in the blue byte of the picture of tile numbers. */
  public static final int SURFACE = TreeSway.SURFACE + 1;

  /** How far the foam reaches from the land, in pixels of the tile pictures. */
  public static final int FOAM_WIDTH = 2;

  /** The share of white that the foam mixes into the water at its peak, next to the land. */
  public static final float MAX_FOAM = 0.55f;

  private Surf() {}

  /**
   * Whether the tile {@code cell} (flags are ignored) is a shore tile: the edges between the open
   * water of the river and the land.
   */
  public static boolean isShore(int cell) {
    return TileConstants.isRiverEdge(cell & TileConstants.NUMBER_MASK);
  }

  /** The surface of the tile {@code cell}: {@link #SURFACE} for a shore tile, else none. */
  public static int surfaceOf(int cell) {
    return isShore(cell) ? SURFACE : WaterShimmer.NONE;
  }
}
