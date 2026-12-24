package micropolisj.presentation.client.photo;

/**
 * What a picture shows: the {@code area} of the map at the {@code scale}, with the chalk or not,
 * and the {@code band} with the caption below the map.
 */
public record PhotoFrame(PhotoArea area, PhotoScale scale, boolean withChalk, PhotoBand band) {
  /** The most pixels a picture may have, so that it fits into memory. */
  public static final long MAX_PIXELS = 64_000_000L;

  /** The edge of a tile of the classic game in pixels. */
  public static final int TILE_PIXELS = 16;

  /** A picture of the map alone. */
  public PhotoFrame(PhotoArea area, PhotoScale scale, boolean withChalk) {
    this(area, scale, withChalk, PhotoBand.NONE);
  }

  /** The same picture with {@code added} below the map. */
  public PhotoFrame with(PhotoBand added) {
    return new PhotoFrame(area, scale, withChalk, added);
  }

  public int pixelWidth() {
    return area.tilesWide() * TILE_PIXELS * scale.getFactor();
  }

  /** The height of the map in the picture. */
  public int mapHeight() {
    return area.tilesHigh() * TILE_PIXELS * scale.getFactor();
  }

  public int pixelHeight() {
    return mapHeight() + band.height();
  }

  /** Refuses a picture above {@link #MAX_PIXELS}. */
  public void requireAllowed() throws PhotoTooLargeException {
    long pixels = (long) pixelWidth() * pixelHeight();
    if (pixels > MAX_PIXELS) {
      throw new PhotoTooLargeException(pixels);
    }
  }
}
