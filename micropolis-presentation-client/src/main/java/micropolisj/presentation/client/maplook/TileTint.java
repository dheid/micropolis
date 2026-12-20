package micropolisj.presentation.client.maplook;

/** Recolors the pixels of a tile when the atlas of the map is built. */
@FunctionalInterface
public interface TileTint {
  /**
   * The color to draw instead of {@code argb}, a pixel of the tile a cell with the value {@code
   * cell} shows.
   */
  int colorOf(int cell, int argb);
}
