package micropolisj.foundation.map;

/** Whether a building stands at the water. */
public final class Waterfront {

  private Waterfront() {}

  /**
   * Whether water is among the tiles around the square of {@code size} tiles whose top left corner
   * is {@code left}, {@code top}, corners included. Tiles outside the map are no water.
   */
  public static boolean touches(TileView tiles, int left, int top, int size) {
    int right = left + size;
    int bottom = top + size;
    for (int x = left - 1; x <= right; x++) {
      if (isWaterAt(tiles, x, top - 1) || isWaterAt(tiles, x, bottom)) {
        return true;
      }
    }
    for (int y = top; y < bottom; y++) {
      if (isWaterAt(tiles, left - 1, y) || isWaterAt(tiles, right, y)) {
        return true;
      }
    }
    return false;
  }

  private static boolean isWaterAt(TileView tiles, int x, int y) {
    return tiles.testBounds(x, y) && TileConstants.isWater(tiles.getTile(x, y));
  }
}
