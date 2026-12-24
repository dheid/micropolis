package micropolisj.presentation.client.network;

import static micropolisj.foundation.map.TileConstants.isZoneAny;
import static micropolisj.foundation.map.TileConstants.isZoneCenter;

import com.google.common.collect.ListMultimap;
import com.google.common.collect.MultimapBuilder;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntPredicate;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.TileConstants;
import micropolisj.foundation.map.TileView;

/**
 * Finds the lines of a network whose loss would cut several zones off its source, such as the only
 * power line to a part of the city.
 *
 * <p>The buildings that carry the network hand it on, but only lines are reported. Zones without a
 * path to the source are not cut off by any line. One search visits the whole map, so callers keep
 * the result instead of asking for each picture.
 */
@RequiredArgsConstructor
public final class NetworkWeakPoints {

  /** Fewer zones are no weak point worth a second line. */
  private static final int LEAST_ZONES = 3;

  /** Whether a tile belongs to the network. */
  private final IntPredicate carries;

  private final NetworkSource source;

  /** The search in the power network, whose source are all plants together. */
  public static NetworkWeakPoints ofPower() {
    return new NetworkWeakPoints(TileConstants::isConductive, new PowerPlants());
  }

  /** The weak lines of the map, a section nearer to the source before those that depend on it. */
  public List<WeakSection> find(TileView map) {
    int width = map.getWidth();
    NetworkGraph network = new NetworkGraph(map, carries);
    SupplyTree tree = new SupplyTree(network.connectedTo(source), network.source());
    int[] zones = tree.countCutOff(tile -> isZoneCenter(map.getTile(tile % width, tile / width)));

    // the tiles of each section by its first one
    ListMultimap<Integer, Integer> sections =
        MultimapBuilder.linkedHashKeys().arrayListValues().build();
    Map<Integer, Integer> firstOf = new HashMap<>();
    for (int tile : tree.outward()) {
      if (zones[tile] >= LEAST_ZONES && !isZoneAny(map.getTile(tile % width, tile / width))) {
        int before = tree.dependsOn(tile);
        // of the tiles that depend on one, at most one cuts off as many zones as that one
        boolean isContinued = zones[before] == zones[tile] && isNeighbor(before, tile, width);
        int first = isContinued ? firstOf.getOrDefault(before, tile) : tile;
        firstOf.put(tile, first);
        sections.put(first, tile);
      }
    }
    return sections.keySet().stream()
        .map(first -> new WeakSection(zones[first], locations(sections.get(first), width)))
        .toList();
  }

  private static boolean isNeighbor(int tile, int other, int width) {
    int columns = Math.abs(tile % width - other % width);
    int rows = Math.abs(tile / width - other / width);
    return columns + rows == 1;
  }

  private static List<CityLocation> locations(List<Integer> tiles, int width) {
    return tiles.stream().map(tile -> new CityLocation(tile % width, tile / width)).toList();
  }
}
