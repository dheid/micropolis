package micropolisj.presentation.client.maplook.terrain;

import static com.google.common.base.Preconditions.checkArgument;

/**
 * How finely the tile shader of the modern mode looks at the map when it is zoomed out: below a
 * tile size of 16 screen pixels one screen pixel covers several pixels of the tile pictures, and
 * picking one of them flickers while the player scrolls. The shader instead averages a grid of
 * {@link #samplesPerAxis} by {@link #samplesPerAxis} points inside the footprint of the screen
 * pixel; this class holds the decision and bounds the work: {@link #MAX_SAMPLES} squared taps per
 * screen pixel at the most.
 */
public final class ZoomOutSampling {
  /** The tile size, in screen pixels, from which one tap is exact: a pixel covers one or less. */
  public static final double FULL_DETAIL_TILE = 16;

  /** The tile size, in screen pixels, below which a grid of {@link #MAX_SAMPLES} is used. */
  public static final double HALF_DETAIL_TILE = 8;

  /** The most samples per axis; it bounds the taps of a screen pixel to its square. */
  public static final int MAX_SAMPLES = 4;

  private static final int PAIR = 2;

  // a display scale such as 1.1 leaves a whole size a little below itself
  private static final double ROUNDING = 0.001;

  private ZoomOutSampling() {}

  /**
   * The number of samples per axis for tiles {@code tileSizeOnScreen} screen pixels wide: 1 from 16
   * pixels up, 2 down to 8 pixels and {@link #MAX_SAMPLES} below.
   */
  public static int samplesPerAxis(double tileSizeOnScreen) {
    checkArgument(tileSizeOnScreen > 0, "The tile size must be positive: %s", tileSizeOnScreen);
    if (tileSizeOnScreen >= FULL_DETAIL_TILE) {
      return 1;
    }
    return tileSizeOnScreen >= HALF_DETAIL_TILE ? PAIR : MAX_SAMPLES;
  }

  /**
   * The number of samples per axis for a picture with {@code pictureTile} pixels for a tile: the
   * same for the same number of its pixels under a pixel of the screen.
   */
  public static int samplesPerAxis(double tileSizeOnScreen, int pictureTile) {
    return samplesPerAxis(tileSizeOnScreen * FULL_DETAIL_TILE / pictureTile);
  }

  /**
   * The edge of a tile in the copy of a picture with {@code pictureTile} pixels for a tile that is
   * drawn for tiles {@code tileSizeOnScreen} screen pixels wide without the shader: never more than
   * the screen shows, so that drawing it leaves no pixel out.
   */
  public static int copyTile(double tileSizeOnScreen, int pictureTile) {
    checkArgument(tileSizeOnScreen > 0, "The tile size must be positive: %s", tileSizeOnScreen);
    return Math.clamp((long) Math.floor(tileSizeOnScreen + ROUNDING), 1, pictureTile);
  }

  /** How many points the shader reads for one screen pixel: the square of the samples per axis. */
  public static int tapsPerPixel(double tileSizeOnScreen) {
    int samples = samplesPerAxis(tileSizeOnScreen);
    return samples * samples;
  }
}
