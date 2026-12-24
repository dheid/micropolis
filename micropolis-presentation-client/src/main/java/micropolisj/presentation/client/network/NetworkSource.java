package micropolisj.presentation.client.network;

import java.util.List;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.TileView;

/**
 * What the zones of a network must stay connected to: the plants for power, the largest part of the
 * roads for traffic. All places together are one source, so a zone is cut off only when it reaches
 * none of them.
 */
@FunctionalInterface
public interface NetworkSource {

  /**
   * The tiles of the network that belong to the source, all of which count as connected. A line
   * tile among them is weak as well if zones reach the other places only through it.
   */
  List<CityLocation> placesOn(TileView map);
}
