package micropolisj.presentation.client.maplook.motion;

import java.util.Set;
import micropolisj.foundation.map.TileLoops;
import micropolisj.foundation.map.TileSpec;
import micropolisj.foundation.map.TileView;
import micropolisj.foundation.map.Tiles;
import org.jspecify.annotations.Nullable;

/**
 * Which chimneys smoke. The classic game draws the smoke of a working coal power plant or
 * industrial zone as a loop of tiles that belong to the building and lie in the top row of its
 * chimney ({@code building-part} with the row offset -1 in {@code tiles.rc}), so a zone without
 * power or a residential zone has none. The turning radar of the airport is such a loop too, so the
 * kind of the building decides as well. Three industrial zones have a chimney but no loop; theirs
 * smokes while the zone has power.
 */
public final class ChimneyTiles {
  /** The row of the building, relative to its center, in which the smoke of a chimney starts. */
  private static final int TOP_ROW = -1;

  /** The values of {@code behavior} in {@code tiles.rc} of the buildings with chimneys. */
  private static final Set<String> SMOKING_BUILDINGS = Set.of("COAL", "INDUSTRIAL");

  /** The centers of the industrial zones with a chimney but no smoke loop, tile numbers. */
  private static final int ZONE_634 = 634;

  private static final int ZONE_661 = 661;
  private static final int ZONE_670 = 670;

  /**
   * How many tile numbers below its center the chimney of such a zone lies: it is right of the
   * center and one row up in a building of 3 by 3 tiles.
   */
  private static final int CENTER_TO_CHIMNEY = 2;

  /** Where in the tile the smoke starts, in sixteenths of a tile from its left edge. */
  public static final int SOURCE_X = 8;

  /** Where in the tile the smoke starts, in sixteenths of a tile from its top edge. */
  public static final int SOURCE_Y = 6;

  /** For each tile whether it is a chimney, a table because a map is scanned tile by tile. */
  private static final boolean[] SMOKING = smokingTiles();

  private ChimneyTiles() {}

  /**
   * Checks whether a chimney smokes now in the tile at {@code x} and {@code y}. It allocates
   * nothing, so that a whole view can be asked tile by tile.
   */
  public static boolean smokes(TileView tiles, int x, int y) {
    int tile = tiles.getTile(x, y);
    return isSmokeLoop(tile) || isPoweredChimney(tiles, x, y, tile);
  }

  private static boolean isSmokeLoop(int tile) {
    return tile < SMOKING.length && SMOKING[tile];
  }

  private static boolean isPoweredChimney(TileView tiles, int x, int y, int tile) {
    int center = tile + CENTER_TO_CHIMNEY;
    if (center != ZONE_634 && center != ZONE_661 && center != ZONE_670) {
      return false;
    }
    int centerX = x - 1;
    int centerY = y + 1;
    return tiles.testBounds(centerX, centerY)
        && tiles.getTile(centerX, centerY) == center
        && tiles.isTilePowered(centerX, centerY);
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
