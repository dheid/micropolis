package micropolisj.presentation.client.chalk;

/**
 * A place on the map in the units of chalk, {@value #UNITS_PER_TILE} to a tile whatever the zoom,
 * which are the pixels of the map of the original game.
 */
public record ChalkPoint(int x, int y) {

  /** How many units a tile is wide and high. */
  public static final int UNITS_PER_TILE = 16;

  /** The place at that pixel of a map drawn with tiles {@code tileSize} pixels large. */
  public static ChalkPoint atPixel(int x, int y, int tileSize) {
    return new ChalkPoint(
        Math.floorDiv(x * UNITS_PER_TILE, tileSize), Math.floorDiv(y * UNITS_PER_TILE, tileSize));
  }

  /** This place, or the nearest one on a map of {@code columns} by {@code rows} tiles. */
  public ChalkPoint within(int columns, int rows) {
    return new ChalkPoint(
        Math.clamp(x, 0, columns * UNITS_PER_TILE - 1),
        Math.clamp(y, 0, rows * UNITS_PER_TILE - 1));
  }

  /** The middle of that tile, where the keyboard draws. */
  public static ChalkPoint centreOf(int tileX, int tileY) {
    return new ChalkPoint(
        tileX * UNITS_PER_TILE + UNITS_PER_TILE / 2, tileY * UNITS_PER_TILE + UNITS_PER_TILE / 2);
  }
}
