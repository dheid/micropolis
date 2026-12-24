package micropolisj.presentation.client.map;

/** The arithmetic of one axis of the view: how far it may scroll and where it must go. */
final class ViewAxis {
  private ViewAxis() {}

  /** The position nearest to {@code wanted} that shows no space beyond the start or the end. */
  static int clamp(int wanted, int mapLength, int viewLength) {
    return Math.clamp(wanted, 0, Math.max(0, mapLength - viewLength));
  }

  /**
   * The position nearest to {@code position} that shows the tile with that number and a tile before
   * and after it. A view shorter than these three has the tile in its middle, and one shorter than
   * the tile shows its start.
   */
  static int reveal(int position, int tile, int tileSize, int viewLength) {
    int room = Math.clamp((viewLength - tileSize) / 2, 0, tileSize);
    int start = tile * tileSize - room;
    if (start < position) {
      return start;
    }
    int end = start + tileSize + 2 * room;
    if (end > position + viewLength) {
      return Math.min(start, end - viewLength);
    }
    return position;
  }

  /**
   * How many tiles of {@code tiles} are in view from the pixel {@code origin} on, partly shown ones
   * included.
   */
  static int tilesShown(int origin, int viewLength, int tileSize, int tiles) {
    int end = Math.min(tiles, Math.ceilDiv(origin + viewLength, tileSize));
    return end - origin / tileSize;
  }
}
