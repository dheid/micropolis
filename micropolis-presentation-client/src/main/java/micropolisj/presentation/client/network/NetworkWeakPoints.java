package micropolisj.presentation.client.network;

import static micropolisj.foundation.map.TileConstants.isRailAny;
import static micropolisj.foundation.map.TileConstants.isRoadAny;
import static micropolisj.foundation.map.TileConstants.isZoneAny;
import static micropolisj.foundation.map.TileConstants.isZoneCenter;

import com.google.common.collect.ListMultimap;
import com.google.common.collect.MultimapBuilder;
import java.util.ArrayList;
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

  private final ZoneAccess zoneAccess;

  /** A search in a network that runs through the zones, which hang on it with their center. */
  public NetworkWeakPoints(IntPredicate carries, NetworkSource source) {
    this(carries, source, (map, center) -> List.of(center));
  }

  /** The search in the power network, whose source are all plants together. */
  public static NetworkWeakPoints ofPower() {
    return new NetworkWeakPoints(TileConstants::isConductive, new PowerPlants());
  }

  /**
   * The search in the road network, whose source is the central block of its main part, see {@code
   * MainRoadPart}. A zone hangs on all roads that touch a side of its building.
   *
   * @param railsCountAsRoads whether rails are part of the network
   */
  public static NetworkWeakPoints ofRoads(boolean railsCountAsRoads) {
    IntPredicate roads =
        railsCountAsRoads ? tile -> isRoadAny(tile) || isRailAny(tile) : TileConstants::isRoadAny;
    return new NetworkWeakPoints(roads, new MainRoadPart(roads), new BesideBuilding());
  }

  /** The weak lines of the map, a section nearer to the source before those that depend on it. */
  public List<WeakSection> find(TileView map) {
    int width = map.getWidth();
    NetworkGraph network = new NetworkGraph(map, carries);
    SupplyTree tree = new SupplyTree(network.connectedTo(source), network.source());
    int[] zones = tree.countCutOff(lastBeforeEachZone(map, tree));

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

  /** For each zone the last tile that all its ways from the source pass. */
  private List<Integer> lastBeforeEachZone(TileView map, SupplyTree tree) {
    int width = map.getWidth();
    List<Integer> last = new ArrayList<>();
    for (int tile = 0; tile < width * map.getHeight(); tile++) {
      if (isZoneCenter(map.getTile(tile % width, tile / width))) {
        last.add(tree.lastOnAllWaysTo(accessOf(map, tile)));
      }
    }
    return last;
  }

  private List<Integer> accessOf(TileView map, int zone) {
    int width = map.getWidth();
    CityLocation center = new CityLocation(zone % width, zone / width);
    return zoneAccess.tilesOf(map, center).stream()
        .map(place -> place.getY() * width + place.getX())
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
