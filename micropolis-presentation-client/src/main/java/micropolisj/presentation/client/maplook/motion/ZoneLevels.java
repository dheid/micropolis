package micropolisj.presentation.client.maplook.motion;

import micropolisj.foundation.map.TileConstants;
import micropolisj.foundation.map.Tiles;
import micropolisj.foundation.map.ZoneType;
import org.jspecify.annotations.Nullable;

/**
 * The density level of a residential, commercial or industrial zone, read from the tile of its
 * center the way the simulation places it: a denser building is another tile with a higher
 * population. Nothing here asks the city.
 */
public final class ZoneLevels {
  /** The level of a tile that is the center of no residential, commercial or industrial zone. */
  public static final int NO_LEVEL = -1;

  private ZoneLevels() {}

  /**
   * The level of the zone whose center is {@code tile}: 0 for an empty zone, higher for a denser
   * one; {@link #NO_LEVEL} for every other tile.
   */
  public static int levelOf(int tile) {
    int number = tile & TileConstants.NUMBER_MASK;
    if (!TileConstants.isZoneCenter(number) || kindOf(number) == null) {
      return NO_LEVEL;
    }
    return Tiles.require(number).getPopulation();
  }

  /**
   * What the change of the center tile from {@code oldTile} to {@code newTile} means: a change of
   * the kind of the zone, to rubble or to anything but a zone is {@link ZoneChange#SAME}.
   */
  public static ZoneChange changeBetween(int oldTile, int newTile) {
    int before = oldTile & TileConstants.NUMBER_MASK;
    int after = newTile & TileConstants.NUMBER_MASK;
    int oldLevel = levelOf(before);
    int newLevel = levelOf(after);
    if (oldLevel == NO_LEVEL || newLevel == NO_LEVEL || kindOf(before) != kindOf(after)) {
      return ZoneChange.SAME;
    }
    return Integer.compare(newLevel, oldLevel) > 0
        ? ZoneChange.GREW
        : newLevel < oldLevel ? ZoneChange.DECLINED : ZoneChange.SAME;
  }

  private static @Nullable ZoneType kindOf(int tile) {
    if (TileConstants.isResidentialZoneAny(tile)) {
      return ZoneType.RESIDENTIAL;
    }
    if (TileConstants.isCommercialZone(tile)) {
      return ZoneType.COMMERCIAL;
    }
    return TileConstants.isIndustrialZone(tile) ? ZoneType.INDUSTRIAL : null;
  }
}
