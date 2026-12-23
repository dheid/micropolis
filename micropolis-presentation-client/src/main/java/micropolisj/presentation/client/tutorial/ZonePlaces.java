package micropolisj.presentation.client.tutorial;

import static micropolisj.foundation.map.TileConstants.isCommercialZone;
import static micropolisj.foundation.map.TileConstants.isIndustrialZone;
import static micropolisj.foundation.map.TileConstants.isResidentialZoneAny;
import static micropolisj.foundation.map.TileConstants.isZoneCenter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.TileView;
import micropolisj.foundation.map.ZoneType;

/** Where the residential, commercial and industrial zones stand, read from the tiles. */
public final class ZonePlaces {
  // a zone takes three by three tiles
  private static final int SIDE = 3;

  private ZonePlaces() {}

  /** Whether the tile is the center of a zone of the type. */
  public static boolean isCenter(char tile, ZoneType type) {
    return isZoneCenter(tile)
        && switch (type) {
          case RESIDENTIAL -> isResidentialZoneAny(tile);
          case COMMERCIAL -> isCommercialZone(tile);
          case INDUSTRIAL -> isIndustrialZone(tile);
        };
  }

  /** The centers of the zones of the type, row by row. */
  public static List<CityLocation> centersOf(TileView tiles, ZoneType type) {
    List<CityLocation> centers = new ArrayList<>();
    for (int y = 0; y < tiles.getHeight(); y++) {
      for (int x = 0; x < tiles.getWidth(); x++) {
        if (isCenter(tiles.getTile(x, y), type)) {
          centers.add(new CityLocation(x, y));
        }
      }
    }
    return centers;
  }

  /** Whether the two zones share a side, so that power passes from one to the other. */
  public static boolean areSideBySide(CityLocation one, CityLocation other) {
    int columns = Math.abs(one.getX() - other.getX());
    int rows = Math.abs(one.getY() - other.getY());
    return (columns == SIDE && rows < SIDE) || (rows == SIDE && columns < SIDE);
  }

  /** Whether the tile belongs to a zone, its houses included. */
  public static boolean isPartOfAZone(TileView tiles, int x, int y) {
    return Arrays.stream(ZoneType.values())
        .flatMap(type -> centersOf(tiles, type).stream())
        .anyMatch(center -> Math.abs(center.getX() - x) <= 1 && Math.abs(center.getY() - y) <= 1);
  }
}
