package micropolisj.presentation.client.photo;

/**
 * What a picture shows: the {@code area} of the map at the {@code scale}, with the chalk or not.
 */
public record PhotoFrame(PhotoArea area, PhotoScale scale, boolean withChalk) {
  /** The most pixels a picture may have, so that it fits into memory. */
  public static final long MAX_PIXELS = 64_000_000L;

  /** The edge of a tile of the classic game in pixels. */
  public static final int TILE_PIXELS = 16;

  public int pixelWidth() {
    return area.tilesWide() * TILE_PIXELS * scale.getFactor();
  }

  public int pixelHeight() {
    return area.tilesHigh() * TILE_PIXELS * scale.getFactor();
  }

  /** Refuses a picture above {@link #MAX_PIXELS}. */
  public void requireAllowed() throws PhotoTooLargeException {
    long pixels = (long) pixelWidth() * pixelHeight();
    if (pixels > MAX_PIXELS) {
      throw new PhotoTooLargeException(pixels);
    }
  }
}
