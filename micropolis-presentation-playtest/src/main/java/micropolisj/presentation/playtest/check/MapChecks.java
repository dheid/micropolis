package micropolisj.presentation.playtest.check;

import static micropolisj.foundation.map.TileConstants.NUMBER_MASK;

import java.util.ArrayList;
import java.util.List;
import micropolisj.foundation.map.CityDimension;
import micropolisj.foundation.map.TileSpec;
import micropolisj.foundation.map.TileView;
import micropolisj.foundation.map.Tiles;
import org.jspecify.annotations.Nullable;

/** Invariants of the map. */
final class MapChecks {

  private MapChecks() {}

  static List<Observation> inspect(TileView city) {
    List<Observation> seen = new ArrayList<>();
    for (int y = 0; y < city.getHeight(); y++) {
      for (int x = 0; x < city.getWidth(); x++) {
        inspectTile(city, x, y, seen);
      }
    }
    return seen;
  }

  private static void inspectTile(TileView city, int x, int y, List<Observation> seen) {
    int number = city.getTile(x, y) & NUMBER_MASK;
    TileSpec spec = Tiles.get(number);
    if (spec == null) {
      seen.add(Observation.onTile(Check.TILE_VALUES, "UNKNOWN_TILE", x, y, "tile " + number));
      return;
    }
    if (spec.isZone()) {
      inspectBuilding(city, x, y, spec.getBuildingSize(), seen);
    }
    if (spec.getOnShutdown() != null && isWithoutPower(city, x, y, spec)) {
      seen.add(
          Observation.onTile(
              Check.POWER,
              "ANIMATED_WITHOUT_POWER",
              x,
              y,
              "tile " + number + " in unpowered zone"));
    }
  }

  /** The zone tile is one column and one row inside of the top left corner of its building. */
  private static void inspectBuilding(
      TileView city, int x, int y, @Nullable CityDimension size, List<Observation> seen) {
    if (size == null) {
      return;
    }
    int right = x - 2 + size.width();
    int bottom = y - 2 + size.height();
    if (!city.testBounds(x - 1, y - 1) || !city.testBounds(right, bottom)) {
      seen.add(
          Observation.onTile(
              Check.BUILDINGS, "OUT_OF_MAP", x, y, "building sticks out of the map"));
      return;
    }
    for (int row = y - 1; row <= bottom; row++) {
      for (int column = x - 1; column <= right; column++) {
        if ((column != x || row != y) && isZoneCenter(city, column, row)) {
          seen.add(
              Observation.onTile(
                  Check.BUILDINGS, "OVERLAPPING", x, y, "another zone at " + column + "," + row));
          return;
        }
      }
    }
  }

  private static boolean isZoneCenter(TileView city, int x, int y) {
    TileSpec spec = Tiles.get(city.getTile(x, y) & NUMBER_MASK);
    return spec != null && spec.isZone();
  }

  /** Whether the zone this part belongs to is still there and has no power. */
  private static boolean isWithoutPower(TileView city, int x, int y, TileSpec part) {
    int centerX = x - part.getOwnerOffsetX();
    int centerY = y - part.getOwnerOffsetY();
    return part.getOwner() != null
        && city.testBounds(centerX, centerY)
        && isZoneCenter(city, centerX, centerY)
        && !city.isTilePowered(centerX, centerY);
  }
}
