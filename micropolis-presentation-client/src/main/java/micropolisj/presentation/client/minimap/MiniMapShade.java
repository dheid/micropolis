package micropolisj.presentation.client.minimap;

/**
 * A square section of an overlay that is shaded over the tiles.
 *
 * @param x the left edge, in tiles
 * @param y the upper edge, in tiles
 * @param size the edge length, in tiles
 * @param argb the color
 */
public record MiniMapShade(int x, int y, int size, int argb) {}
