package micropolisj.gameplay.power;

import static micropolisj.foundation.map.TileConstants.NUCLEAR;
import static micropolisj.foundation.map.TileConstants.POWERPLANT;
import static micropolisj.foundation.map.TileConstants.SOLAR_PLANT;
import static micropolisj.foundation.map.TileConstants.WIND_PLANT;

import java.util.List;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.CityMap;

/** Finds the power plants on a map by their center tiles, as the map scan meets them. */
public final class PlantFinder {
  private PlantFinder() {}

  /**
   * Adds the place of every plant to {@code found}, row by row.
   *
   * @return how many plants of each kind there are
   */
  public static PlantCount find(CityMap map, List<CityLocation> found) {
    int coal = 0;
    int nuclear = 0;
    int wind = 0;
    int solar = 0;
    for (int y = 0; y < map.getHeight(); y++) {
      for (int x = 0; x < map.getWidth(); x++) {
        switch (map.getTile(x, y)) {
          case NUCLEAR -> {
            nuclear++;
            found.add(new CityLocation(x, y));
          }
          case POWERPLANT -> {
            coal++;
            found.add(new CityLocation(x, y));
          }
          case WIND_PLANT -> {
            wind++;
            found.add(new CityLocation(x, y));
          }
          case SOLAR_PLANT -> {
            solar++;
            found.add(new CityLocation(x, y));
          }
          default -> {
            // no plant
          }
        }
      }
    }
    return new PlantCount(coal, nuclear, wind, solar);
  }
}
