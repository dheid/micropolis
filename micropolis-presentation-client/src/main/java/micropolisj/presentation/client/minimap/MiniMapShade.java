package micropolisj.presentation.client.minimap;

/**
 * A square section of an overlay that is shaded over the tiles.
 *
 * @param x the left edge, in tiles
 * @param y the upper edge, in tiles
 * @param size the edge length, in tiles
 * @param argb the color
 * @param hatched whether diagonal lines cross it, so that it differs without its color
 */
public record MiniMapShade(int x, int y, int size, int argb, boolean hatched) {
  /** A section without lines. */
  public MiniMapShade(int x, int y, int size, int argb) {
    this(x, y, size, argb, /* hatched= */ false);
  }
}
