package micropolisj.presentation.client.photo;

/** What the picture is made of: the map as it looks now, which the front end draws. */
public interface PhotoSource {
  /** The whole map in tiles. */
  PhotoArea wholeMap();

  /** The tiles that the map shows in the window now, partly shown ones included. */
  PhotoArea visibleTiles();

  /** The height in pixels that {@code caption} needs below the map of {@code frame}. */
  int bandHeight(String caption, PhotoFrame frame);

  /**
   * The PNG file of the {@code frame} with the effects that are switched on, without cursor and
   * tool preview. It may be called off the UI thread, because the simulation stands still.
   */
  byte[] picture(PhotoFrame frame);
}
