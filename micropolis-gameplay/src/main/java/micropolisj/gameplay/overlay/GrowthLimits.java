package micropolisj.gameplay.overlay;

import static micropolisj.foundation.map.TileConstants.HHTHR;
import static micropolisj.foundation.map.TileConstants.LHTHR;

import micropolisj.foundation.map.TileView;

/**
 * The limits at which a zone with demand stops growing. The zones grow by them and the query names
 * them, so that the query cannot drift from the simulation.
 */
public final class GrowthLimits {
  /** Houses of a zone that is ready to become a full-size building. */
  public static final int MAX_HOUSES = 8;

  /** Population density up to which eight houses do not become a full-size building. */
  private static final int SPARSE_DENSITY = 64;

  private static final int MAX_COMMERCIAL_POPULATION = 5;
  private static final int LAND_VALUE_PER_DENSITY = 32;

  private GrowthLimits() {}

  /** Whether a commercial zone of this population is below the largest size. */
  public static boolean hasRoomToGrow(int commercialPopulation) {
    return commercialPopulation < MAX_COMMERCIAL_POPULATION;
  }

  /** Whether the land is too cheap for a commercial zone of this population to grow. */
  public static boolean isHeldByLandValue(int commercialPopulation, int landValue) {
    return commercialPopulation > landValue / LAND_VALUE_PER_DENSITY;
  }

  /**
   * Whether eight houses wait for a denser neighborhood.
   *
   * @param blocksAnyway whether {@link
   *     micropolisj.gameplay.setting.CityRule#HOUSES_GROW_INTO_BLOCKS} is on
   */
  public static boolean waitsForNeighbors(boolean blocksAnyway, int populationDensity) {
    return !blocksAnyway && populationDensity <= SPARSE_DENSITY;
  }

  /** The little houses of the residential zone around {@code x}, {@code y}. */
  public static int countHouses(TileView map, int x, int y) {
    int count = 0;
    for (int column = x - 1; column <= x + 1; column++) {
      for (int row = y - 1; row <= y + 1; row++) {
        if (map.testBounds(column, row) && isHouse(map.getTile(column, row))) {
          count++;
        }
      }
    }
    return count;
  }

  private static boolean isHouse(int tile) {
    return tile >= LHTHR && tile <= HHTHR;
  }
}
