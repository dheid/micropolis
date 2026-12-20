package micropolisj.presentation.client.maplook.motion;

import static micropolisj.foundation.map.TileConstants.LOMASK;

import micropolisj.foundation.map.TileLoops;
import micropolisj.foundation.map.TileSpec;
import micropolisj.foundation.map.Tiles;
import org.jspecify.annotations.Nullable;

/**
 * Which tiles have a chimney that smokes. The classic game draws the smoke of a working coal power
 * plant or industrial zone as a loop of tiles that belong to the building and lie in the top row of
 * its chimney ({@code building-part} with the row offset -1 in {@code tiles.rc}); these are the
 * chimneys, so a zone without power or a residential zone has none.
 */
public final class ChimneyTiles {
  /** The row of the building, relative to its center, in which the smoke of a chimney starts. */
  private static final int TOP_ROW = -1;

  /** Where in the tile the smoke starts, in sixteenths of a tile from its left edge. */
  public static final int SOURCE_X = 8;

  /** Where in the tile the smoke starts, in sixteenths of a tile from its top edge. */
  public static final int SOURCE_Y = 6;

  /** For each tile whether it is a chimney, a table because a map is scanned tile by tile. */
  private static final boolean[] SMOKING = smokingTiles();

  private ChimneyTiles() {}

  /** Checks whether the tile has a smoking chimney; a number without a tile is none. */
  public static boolean isChimney(int tile) {
    return tile >= 0 && tile < SMOKING.length && SMOKING[tile];
  }

  private static boolean[] smokingTiles() {
    boolean[] table = new boolean[LOMASK + 1];
    for (int tile = 0; tile < table.length; tile++) {
      table[tile] = hasChimney(tile);
    }
    return table;
  }

  private static boolean hasChimney(int tile) {
    @Nullable TileSpec spec = Tiles.get(tile);
    return spec != null
        && spec.getOwner() != null
        && spec.getOwnerOffsetY() == TOP_ROW
        && TileLoops.isLooping(tile);
  }
}
