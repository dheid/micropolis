package micropolisj.presentation.client.maplook;

import static com.google.common.base.Preconditions.checkArgument;

import micropolisj.foundation.map.TileConstants;

/**
 * Where the tile shader of the modern mode redraws the zoomed-in pixel art with smooth edges (xBR,
 * #1238) and where it keeps sharp bilinear scaling. The upscaler turns the checker dithering of the
 * woods into worm-like streaks, so the woods keep sharp bilinear; water, dotted roofs and shores
 * look right and are upscaled. Below tiles of {@link #MIN_TILE_SIZE} screen pixels the result
 * cannot be told from sharp bilinear, which is much cheaper.
 */
public final class UpscaleChoice {
  /** The tile size, in screen pixels, from which the shader upscales. */
  public static final double MIN_TILE_SIZE = 24;

  /** The value of the mask at a tile that is upscaled; a tile that is not has 0. */
  public static final int UPSCALED_MASK = 255;

  private UpscaleChoice() {}

  /** Whether the tile {@code cell} (flags are ignored) is upscaled: all but the woods. */
  public static boolean isUpscaled(int cell) {
    int tile = cell & TileConstants.NUMBER_MASK;
    return tile < TileConstants.WOODS_LOW || tile > TileConstants.WOODS5;
  }

  /** The value of the mask at the tile {@code cell}: {@link #UPSCALED_MASK} or 0. */
  public static int maskOf(int cell) {
    return isUpscaled(cell) ? UPSCALED_MASK : 0;
  }

  /** Whether tiles {@code tileSizeOnScreen} screen pixels wide are upscaled at all. */
  public static boolean isUpscaledAt(double tileSizeOnScreen) {
    checkArgument(tileSizeOnScreen > 0, "The tile size must be positive: %s", tileSizeOnScreen);
    return tileSizeOnScreen >= MIN_TILE_SIZE;
  }

  /**
   * Whether tiles {@code tileSizeOnScreen} screen pixels wide are upscaled from a picture with
   * {@code pictureTile} pixels for a tile: only where the screen shows more pixels than it has.
   */
  public static boolean isUpscaledAt(double tileSizeOnScreen, int pictureTile) {
    return isUpscaledAt(tileSizeOnScreen) && tileSizeOnScreen > pictureTile;
  }
}
