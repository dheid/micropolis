package micropolisj.presentation.client.maplook;

import micropolisj.foundation.map.TileConstants;

/**
 * Which tiles of the map move as water (open water and flood) in the modern mode, and how far the
 * movement has come. The tile shader draws it, advanced by the tile loops the map counts anyway, so
 * that no timer is added.
 */
public final class WaterShimmer {
  /** The surface of a tile that does not move. */
  public static final int NONE = 0;

  /** The surface of a tile that holds water only, on which glints wander. */
  public static final int OPEN_WATER = 1;

  /** The surface of flood water, which churns. */
  public static final int FLOOD = 2;

  /** After so many steps of the tile loops the pattern starts again. */
  public static final int CYCLE_LOOPS = 32;

  private WaterShimmer() {}

  /**
   * The kind of surface of the tile {@code cell}: shore tiles hold land too, so they stay still.
   */
  public static int surfaceOf(int cell) {
    if (cell >= TileConstants.FLOOD && cell <= TileConstants.FLOOD + 3) {
      return FLOOD;
    }
    return cell >= TileConstants.RIVER && cell <= TileConstants.CHANNEL ? OPEN_WATER : NONE;
  }

  /**
   * How far the pattern has moved at {@code loopFrame}, from 0 to below 2π: it never grows large,
   * because a shader computes with little precision.
   */
  public static float phaseOf(int loopFrame) {
    return (float) (Math.floorMod(loopFrame, CYCLE_LOOPS) * 2 * Math.PI / CYCLE_LOOPS);
  }
}
