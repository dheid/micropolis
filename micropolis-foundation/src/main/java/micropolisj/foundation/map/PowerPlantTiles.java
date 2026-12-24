package micropolisj.foundation.map;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/** The center tiles of the power plants. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class PowerPlantTiles {

  /** Whether the tile is the center of a power plant of any kind. */
  public static boolean isCenter(int tile) {
    return switch (tile) {
      case TileConstants.POWERPLANT,
          TileConstants.NUCLEAR,
          TileConstants.WIND_PLANT,
          TileConstants.SOLAR_PLANT ->
          true;
      default -> false;
    };
  }
}
