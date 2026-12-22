package micropolisj.gameplay;

import static micropolisj.foundation.map.TileConstants.HHTHR;
import static micropolisj.foundation.map.TileConstants.LHTHR;
import static micropolisj.foundation.map.TileConstants.RESCLR;
import static micropolisj.foundation.map.TileConstants.isZoneCenter;

import java.util.Optional;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.TileSpec;
import micropolisj.foundation.map.Tiles;
import org.jspecify.annotations.Nullable;

/** Finds the zone or building that a tile of the map belongs to. */
@RequiredArgsConstructor
final class BuildingCenters {

  private final CityMap map;

  /** The center of the zone or building at {@code x}, {@code y}; empty for any other tile. */
  Optional<CityLocation> centerOf(int x, int y) {
    int tile = map.getTile(x, y);
    if (isZoneCenter(tile)) {
      return Optional.of(new CityLocation(x, y));
    }
    if (tile >= LHTHR && tile <= HHTHR) {
      return emptyZoneBeside(x, y);
    }
    return ownerCenter(x, y, Tiles.get(tile));
  }

  private Optional<CityLocation> ownerCenter(int x, int y, @Nullable TileSpec part) {
    if (part == null || part.getOwner() == null) {
      return Optional.empty();
    }
    int centerX = x - part.getOwnerOffsetX();
    int centerY = y - part.getOwnerOffsetY();
    return map.testBounds(centerX, centerY) && isZoneCenter(map.getTile(centerX, centerY))
        ? Optional.of(new CityLocation(centerX, centerY))
        : Optional.empty();
  }

  /**
   * A house has no center of its own, so the empty zone it stands in is the one whose center lies
   * beside it: the center of any other zone is farther away.
   */
  private Optional<CityLocation> emptyZoneBeside(int x, int y) {
    for (int column = x - 1; column <= x + 1; column++) {
      for (int row = y - 1; row <= y + 1; row++) {
        if (map.testBounds(column, row) && map.getTile(column, row) == RESCLR) {
          return locationOf(column, row);
        }
      }
    }
    return Optional.empty();
  }

  private static Optional<CityLocation> locationOf(int x, int y) {
    return Optional.of(new CityLocation(x, y));
  }
}
