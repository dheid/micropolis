package micropolisj.gameplay.power;

import micropolisj.foundation.map.TileConstants;

/** The coal, nuclear and wind plants of a city, and the power they supply together. */
public record PlantCount(int coal, int nuclear, int wind) {

  /** Tiles that a plant of each kind can supply. */
  private static final int COAL_PLANT_CAPACITY = 700;

  private static final int NUCLEAR_PLANT_CAPACITY = 2000;

  private static final int WIND_PLANT_CAPACITY = 30;

  /** The number of tiles the plant with this center tile supplies, 0 if it is no plant. */
  static int capacityOf(char tile) {
    return switch (tile) {
      case TileConstants.POWERPLANT -> COAL_PLANT_CAPACITY;
      case TileConstants.NUCLEAR -> NUCLEAR_PLANT_CAPACITY;
      case TileConstants.WIND_PLANT -> WIND_PLANT_CAPACITY;
      default -> 0;
    };
  }

  /** The number of tiles the plants supply. */
  public int capacity() {
    return coal * COAL_PLANT_CAPACITY
        + nuclear * NUCLEAR_PLANT_CAPACITY
        + wind * WIND_PLANT_CAPACITY;
  }
}
