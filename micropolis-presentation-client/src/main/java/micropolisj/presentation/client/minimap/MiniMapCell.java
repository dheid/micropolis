package micropolisj.presentation.client.minimap;

/**
 * What one tile of the small map shows: the image of a tile, or one flat color.
 *
 * @param tile the tile to draw, or {@link #NO_TILE} where the cell is a color
 * @param argb the color to fill the cell with when it has no tile
 */
public record MiniMapCell(int tile, int argb) {
  /** The tile of a cell that is only a color. */
  public static final int NO_TILE = -1;

  public static MiniMapCell ofTile(int tile) {
    return new MiniMapCell(tile, 0);
  }

  public static MiniMapCell ofColor(int argb) {
    return new MiniMapCell(NO_TILE, argb);
  }

  public boolean isColor() {
    return tile == NO_TILE;
  }
}
