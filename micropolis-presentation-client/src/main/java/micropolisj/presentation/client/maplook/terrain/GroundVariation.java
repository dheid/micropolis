package micropolisj.presentation.client.maplook.terrain;

import micropolisj.foundation.map.TileConstants;

/**
 * Which tiles are natural ground (bare land, woods, open water and shores) and how strongly the
 * modern mode lets brightness and hue drift over it, so that equal tiles do not look like
 * wallpaper. The tile shader computes the drift from the map position; this class holds the
 * decisions and numbers.
 */
public final class GroundVariation {
  /** The first tile number of natural ground: bare land. */
  public static final int FIRST_NATURAL = TileConstants.DIRT;

  /**
   * The last tile number of natural ground, but for the ends of woods that only maps draw ({@link
   * WoodEdges}): the woods. The parks of a single tile that follow are laid out, and a bent border
   * would dent their ponds and paths.
   */
  public static final int LAST_NATURAL = TileConstants.WOODS_HIGH;

  /** The width of a patch of lighter or darker ground, in tiles. */
  public static final int PATCH_TILES = 7;

  /** The largest change of brightness, from 0 to 1. */
  public static final float MAX_LIGHT = 0.06f;

  /** The largest change of hue toward yellow or blue, from 0 to 1. */
  public static final float MAX_HUE = 0.03f;

  /** The value of the mask at a tile of natural ground. */
  public static final int NATURAL_MASK = 255;

  private GroundVariation() {}

  /** Whether the tile {@code cell} (flags are ignored) is natural ground. */
  public static boolean isNaturalGround(int cell) {
    int tile = cell & TileConstants.NUMBER_MASK;
    return (tile >= FIRST_NATURAL && tile <= LAST_NATURAL) || WoodEdges.isWoods(tile);
  }

  /** The value of the mask at the tile {@code cell}: 255 for natural ground, else 0. */
  public static int maskOf(int cell) {
    return isNaturalGround(cell) ? NATURAL_MASK : 0;
  }
}
