package micropolisj.presentation.client.maplook;

import static micropolisj.foundation.map.TileConstants.HOUSE;
import static micropolisj.foundation.map.TileConstants.LASTZONE;
import static micropolisj.foundation.map.TileConstants.WIND_PLANT;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import micropolisj.foundation.map.TileSpec;
import micropolisj.foundation.map.Tiles;
import org.jspecify.annotations.Nullable;

/**
 * Which tiles belong to a building with windows, whose bright pixels are lights at night. The
 * classic houses and zones are one range of numbers. The moving parts of buildings (radar,
 * football, reactor, smoking chimneys) and the buildings of the modern mode lie above it between
 * roads, bridges and effects, so the tile definitions tell them apart.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class WindowTiles {
  /** For each tile whether it has windows, a table because every tile of the map is asked for. */
  private static final boolean[] WINDOWS = windowTiles();

  /** Whether the tile has windows that a tint may leave lit; a number without a tile has none. */
  public static boolean hasWindows(int tile) {
    return tile >= 0 && tile < WINDOWS.length && WINDOWS[tile];
  }

  /**
   * The tile that knows its place in the building that {@code tile} is a part of, or null for a
   * tile that is no part around a center. This is the tile itself for most; the turning reactor
   * does not name its building, but the still tile that it becomes without power does.
   */
  public static @Nullable TileSpec buildingPartOf(int tile) {
    @Nullable TileSpec spec = Tiles.get(tile);
    if (spec == null || spec.getOwner() != null) {
      return spec;
    }
    @Nullable TileSpec still = spec.getOnShutdown();
    return still != null && still.getOwner() != null ? still : null;
  }

  private static boolean[] windowTiles() {
    boolean[] table = new boolean[Tiles.count()];
    for (int tile = 0; tile < table.length; tile++) {
      table[tile] = tile >= HOUSE && (tile <= LASTZONE || isPartOfLaterBuilding(tile));
    }
    return table;
  }

  // the wind plant is a mast without windows: its bright pixels are the blades of the rotor
  private static boolean isPartOfLaterBuilding(int tile) {
    @Nullable TileSpec spec = Tiles.get(tile);
    boolean isCenter = spec != null && spec.isZone() && tile != WIND_PLANT;
    return isCenter || buildingPartOf(tile) != null;
  }
}
