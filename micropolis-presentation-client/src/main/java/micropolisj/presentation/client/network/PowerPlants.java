package micropolisj.presentation.client.network;

import java.util.ArrayList;
import java.util.List;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.PowerPlantTiles;
import micropolisj.foundation.map.TileView;

/**
 * The source of the power: the centers of all plants on the map. The list of the engine is no
 * replacement, because each distribution of the power empties it.
 */
final class PowerPlants implements NetworkSource {

  @Override
  public List<CityLocation> placesOn(TileView map) {
    List<CityLocation> plants = new ArrayList<>();
    for (int y = 0; y < map.getHeight(); y++) {
      for (int x = 0; x < map.getWidth(); x++) {
        if (PowerPlantTiles.isCenter(map.getTile(x, y))) {
          plants.add(new CityLocation(x, y));
        }
      }
    }
    return plants;
  }
}
