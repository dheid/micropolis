package micropolisj.presentation.client.photo;

/**
 * The band below the map picture, which carries its caption.
 *
 * @param text the caption, empty for a picture without a band
 * @param height the height of the band in pixels of the picture, as the front end lays the text out
 */
public record PhotoBand(String text, int height) {
  /** A picture without a caption. */
  public static final PhotoBand NONE = new PhotoBand("", 0);
}
