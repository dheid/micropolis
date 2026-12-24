package micropolisj.presentation.client.network;

import java.util.List;
import micropolisj.foundation.map.CityLocation;

/**
 * Line tiles in a row, of which each one alone would cut off the same zones if it were lost.
 *
 * @param zonesCutOff how many zones lose every path to the source with any one of the tiles
 * @param tiles the tiles in their order from the source to the zones
 */
public record WeakSection(int zonesCutOff, List<CityLocation> tiles) {

  public WeakSection {
    tiles = List.copyOf(tiles);
  }

  /** The tile in the middle of the section, where the small map marks it. */
  public CityLocation middle() {
    return tiles.get(tiles.size() / 2);
  }
}
