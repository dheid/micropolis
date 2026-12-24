package micropolisj.presentation.client.network;

import java.util.List;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.TileView;

/**
 * Where a zone hangs on a network. A zone is cut off only when all of these tiles that reach the
 * source are cut off from it.
 */
@FunctionalInterface
public interface ZoneAccess {

  /**
   * The tiles through which the zone with the given center uses the network. Those that are no part
   * of the network, or of a part without the source, count for nothing.
   */
  List<CityLocation> tilesOf(TileView map, CityLocation center);
}
