package micropolisj.presentation.client.maplook.terrain;

import micropolisj.foundation.map.TileConstants;
import micropolisj.foundation.timing.WindDirection;
import micropolisj.presentation.client.maplook.WaterShimmer;

/**
 * Which tiles of the map sway in the wind in the modern mode (woods), and how much. The tile shader
 * shifts the crowns sideways, leaning with the wind ({@link #leanOf}), moved by the same phase as
 * the shimmer of the water (one cycle of {@link WaterShimmer#CYCLE_LOOPS} steps of the tile loops),
 * so that no timer is added; this class holds the decisions and numbers.
 */
public final class TreeSway {
  /** The surface of a tile with trees, in the blue byte of the picture of tile numbers. */
  public static final int SURFACE = WaterShimmer.FLOOD + 1;

  /** The largest shift of a crown, in sixteenths of a tile, in the middle of its height. */
  public static final float MAX_SHIFT = 0.6f;

  /** The length of the wave that runs over the map, in tiles. */
  public static final int WAVE_TILES = 9;

  private TreeSway() {}

  /**
   * Where the crowns lean while the wind blows: 1 to the right (east), -1 to the left (west) and 0
   * for a wind to the north or south, where they swing to both sides alike.
   */
  public static int leanOf(WindDirection wind) {
    return wind.dx();
  }

  /** Whether the tile {@code cell} (flags are ignored) shows woods or a park of one tile. */
  public static boolean isTree(int cell) {
    return WoodEdges.isWoods(cell) || isPark(cell);
  }

  /**
   * The surface of the tile {@code cell}: {@link #SURFACE} for the woods of the map, else none. The
   * parks of a single tile stand still, because a bench and a pond would sway with their trees.
   */
  public static int surfaceOf(int cell) {
    return WoodEdges.isWoods(cell) ? SURFACE : WaterShimmer.NONE;
  }

  private static boolean isPark(int cell) {
    int tile = cell & TileConstants.NUMBER_MASK;
    return tile >= TileConstants.WOODS2 && tile <= TileConstants.WOODS5;
  }
}
