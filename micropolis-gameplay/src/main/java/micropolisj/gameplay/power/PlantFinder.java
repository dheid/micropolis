package micropolisj.gameplay.power;

import static micropolisj.foundation.map.TileConstants.NUCLEAR;
import static micropolisj.foundation.map.TileConstants.POWERPLANT;

import java.util.List;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.CityMap;

/** Finds the power plants on a map by their center tiles, as the map scan meets them. */
public final class PlantFinder {
  private PlantFinder() {}

  /**
   * Adds the place of every plant to {@code found}, row by row.
   *
   * @return how many coal and nuclear plants there are
   */
  public static PlantCount find(CityMap map, List<CityLocation> found) {
    int coal = 0;
    int nuclear = 0;
    for (int y = 0; y < map.getHeight(); y++) {
      for (int x = 0; x < map.getWidth(); x++) {
        int tile = map.getTile(x, y);
        if (tile == NUCLEAR) {
          nuclear++;
          found.add(new CityLocation(x, y));
        } else if (tile == POWERPLANT) {
          coal++;
          found.add(new CityLocation(x, y));
        }
      }
    }
    return new PlantCount(coal, nuclear);
  }
}
