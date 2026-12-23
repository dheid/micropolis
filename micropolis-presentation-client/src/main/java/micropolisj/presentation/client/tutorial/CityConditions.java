package micropolisj.presentation.client.tutorial;

import static micropolisj.foundation.map.TileConstants.isCommercialZone;
import static micropolisj.foundation.map.TileConstants.isIndustrialZone;
import static micropolisj.foundation.map.TileConstants.isResidentialZoneAny;
import static micropolisj.foundation.map.TileConstants.isZoneCenter;

import java.util.List;
import java.util.function.BiPredicate;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.TileConstants;
import micropolisj.foundation.map.TileView;
import micropolisj.foundation.map.ZoneType;

/**
 * Conditions about what stands on the map. They read the tiles, not the census, so that they also
 * hold while the game is paused.
 */
public final class CityConditions {

  private CityConditions() {}

  /** A power plant of any kind stands in the city. */
  public static StepCondition powerPlant() {
    return city -> anyPlace(city.tiles(), (x, y) -> isPowerPlant(city.tiles().getTile(x, y)));
  }

  /** A zone of the type stands in the city, empty or built up. */
  public static StepCondition zone(ZoneType type) {
    return city -> anyPlace(city.tiles(), (x, y) -> isZone(city.tiles().getTile(x, y), type));
  }

  /** A zone of the type has power. */
  public static StepCondition poweredZone(ZoneType type) {
    return city -> anyPlace(city.tiles(), (x, y) -> isPoweredZone(city.tiles(), x, y, type));
  }

  /** A zone of the type has power and a road, a rail or a served station beside it. */
  public static StepCondition connectedZone(ZoneType type) {
    return city -> {
      List<CityLocation> roadless = city.zonesWithoutRoad();
      return anyPlace(
          city.tiles(),
          (x, y) ->
              isPoweredZone(city.tiles(), x, y, type)
                  && !roadless.contains(new CityLocation(x, y)));
    };
  }

  private static boolean isPoweredZone(TileView tiles, int x, int y, ZoneType type) {
    return isZone(tiles.getTile(x, y), type) && tiles.isTilePowered(x, y);
  }

  private static boolean isPowerPlant(char tile) {
    return switch (tile) {
      case TileConstants.POWERPLANT,
          TileConstants.NUCLEAR,
          TileConstants.WIND_PLANT,
          TileConstants.SOLAR_PLANT ->
          true;
      default -> false;
    };
  }

  private static boolean isZone(char tile, ZoneType type) {
    return isZoneCenter(tile)
        && switch (type) {
          case RESIDENTIAL -> isResidentialZoneAny(tile);
          case COMMERCIAL -> isCommercialZone(tile);
          case INDUSTRIAL -> isIndustrialZone(tile);
        };
  }

  private static boolean anyPlace(TileView tiles, BiPredicate<Integer, Integer> wanted) {
    for (int y = 0; y < tiles.getHeight(); y++) {
      for (int x = 0; x < tiles.getWidth(); x++) {
        if (wanted.test(x, y)) {
          return true;
        }
      }
    }
    return false;
  }
}
