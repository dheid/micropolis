package micropolisj.presentation.client.maplook.motion;

import java.util.Set;
import micropolisj.foundation.map.TileLoops;
import micropolisj.foundation.map.TileSpec;
import micropolisj.foundation.map.Tiles;
import org.jspecify.annotations.Nullable;

/**
 * Which tiles have a chimney that smokes. The classic game draws the smoke of a working coal power
 * plant or industrial zone as a loop of tiles that belong to the building and lie in the top row of
 * its chimney ({@code building-part} with the row offset -1 in {@code tiles.rc}); these are the
 * chimneys, so a zone without power or a residential zone has none. The turning radar of the
 * airport is such a loop too, so the kind of the building decides as well.
 */
public final class ChimneyTiles {
  /** The row of the building, relative to its center, in which the smoke of a chimney starts. */
  private static final int TOP_ROW = -1;

  /** The values of {@code behavior} in {@code tiles.rc} of the buildings with chimneys. */
  private static final Set<String> SMOKING_BUILDINGS = Set.of("COAL", "INDUSTRIAL");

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
    boolean[] table = new boolean[Tiles.count()];
    for (int tile = 0; tile < table.length; tile++) {
      table[tile] = hasChimney(tile);
    }
    return table;
  }

  private static boolean hasChimney(int tile) {
    @Nullable TileSpec spec = Tiles.get(tile);
    return spec != null
        && spec.getOwnerOffsetY() == TOP_ROW
        && TileLoops.isLooping(tile)
        && isSmokingBuilding(spec.getOwner());
  }

  private static boolean isSmokingBuilding(@Nullable TileSpec building) {
    @Nullable String behavior = building == null ? null : building.getAttribute("behavior");
    return behavior != null && SMOKING_BUILDINGS.contains(behavior);
  }
}
