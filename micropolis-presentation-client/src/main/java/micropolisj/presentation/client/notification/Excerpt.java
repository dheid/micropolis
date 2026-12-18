package micropolisj.presentation.client.notification;

/** Which part of the map the notification shows around a place. */
public final class Excerpt {
  private Excerpt() {}

  /**
   * The first pixel of the excerpt along one axis: the tile {@code tile} in the middle of a view
   * {@code view} pixels wide, but never beyond the {@code map} pixels of the map.
   *
   * @param tile the column or row of the place
   * @param tileSize the width of a tile in pixels
   * @param view the width or height of the view in pixels
   * @param map the width or height of the whole map in pixels
   */
  public static int origin(int tile, int tileSize, int view, int map) {
    int centered = tile * tileSize + tileSize / 2 - view / 2;
    return Math.max(0, Math.min(centered, map - view));
  }
}
