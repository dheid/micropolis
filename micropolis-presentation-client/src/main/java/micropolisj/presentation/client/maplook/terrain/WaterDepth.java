package micropolisj.presentation.client.maplook.terrain;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import micropolisj.foundation.map.TileConstants;

/**
 * How deep the water of the modern mode looks: it darkens toward a deep blue away from the shore,
 * is tinted green in the shallows, and by day small points of sunlight glitter on it. A shader
 * reads a mask of the water (one pixel per tile), takes the share of water on two rings around a
 * pixel as its depth and draws the rest; this class holds the decisions and the numbers.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class WaterDepth {
  /** The mask value of a tile of open water. */
  public static final int OPEN_WATER_MASK = 255;

  /** The mask value of a shore tile, which holds water and land in equal parts. */
  public static final int SHORE_MASK = 128;

  /** The distance in tiles from the shore at which the water reaches its full depth. */
  public static final int DEEP_TILES = 5;

  /** The largest darkening of deep water, as the alpha of the deep blue laid over it. */
  public static final float MAX_DEPTH = 0.3f;

  /** The strength of the green tint of the shallows, at the shore. */
  public static final float SHALLOW_STRENGTH = 0.12f;

  /** The share of the water pixels that sparkle. */
  public static final float GLITTER_SHARE = 0.004f;

  /** The time a sparkle needs to come round, in milliseconds. */
  public static final int GLITTER_MILLIS = 1400;

  /** The share of that time in which a sparkle is lit. */
  public static final float GLITTER_LIT = 0.35f;

  /** The largest brightening of a sparkle. */
  public static final float MAX_GLITTER = 0.4f;

  /** How often the glitter is drawn anew. */
  public static final int GLITTER_FRAMES_PER_SECOND = 10;

  private static final float[] DEEP_TINT = {0.02f, 0.12f, 0.35f};
  private static final float[] SHALLOW_TINT = {0.35f, 0.85f, 0.65f};

  /** The deep blue, as red, green and blue from 0 to 1. */
  public static float[] deepTint() {
    return DEEP_TINT.clone();
  }

  /** The green of the shallows, as red, green and blue from 0 to 1. */
  public static float[] shallowTint() {
    return SHALLOW_TINT.clone();
  }

  /**
   * Whether the tile {@code cell} holds water: open water and the shores, not flood or a bridge.
   */
  public static boolean isWater(int cell) {
    return maskOf(cell) != 0;
  }

  /** The value of the water mask at the tile {@code cell}; flags are ignored. */
  public static int maskOf(int cell) {
    int tile = cell & TileConstants.NUMBER_MASK;
    if (tile >= TileConstants.RIVER && tile <= TileConstants.CHANNEL) {
      return OPEN_WATER_MASK;
    }
    return TileConstants.isRiverEdge(tile) ? SHORE_MASK : 0;
  }

  /** How far the glitter has come {@code millis} after the start, from 0 to below 1. */
  public static float glitterPhaseOf(int millis) {
    return (float) Math.floorMod(millis, GLITTER_MILLIS) / GLITTER_MILLIS;
  }
}
