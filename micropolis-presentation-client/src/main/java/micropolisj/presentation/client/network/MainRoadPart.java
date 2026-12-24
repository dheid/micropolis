package micropolisj.presentation.client.network;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.IntPredicate;
import java.util.stream.IntStream;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.TileView;
import org.jgrapht.Graph;
import org.jgrapht.alg.connectivity.ConnectivityInspector;
import org.jgrapht.graph.DefaultEdge;

/**
 * The source of the roads, which have no plants: the central block of their main part.
 *
 * <p>The main part is the connected part of the network with the most tiles, of equally large ones
 * that with the first tile in reading order. A block is a largest set of tiles that holds together
 * after the loss of any one of them. The central block is the one that stays in the largest part
 * after the loss of any tile. So a zone counts as cut off by a tile when its roads no longer reach
 * the largest part that remains without the tile, also on roads without any loop.
 *
 * <p>It is found at the tile whose loss leaves the smallest largest part: it is the block of that
 * tile which leads into this part.
 */
@RequiredArgsConstructor
final class MainRoadPart implements NetworkSource {

  /** Whether a tile belongs to the network. */
  private final IntPredicate carries;

  @Override
  public List<CityLocation> placesOn(TileView map) {
    NetworkGraph network = new NetworkGraph(map, carries);
    Graph<Integer, DefaultEdge> roads = network.connectedTo(view -> List.of());
    roads.removeVertex(network.source());
    int width = map.getWidth();
    return new ConnectivityInspector<>(roads)
        .connectedSets().stream()
            .max((one, other) ->
                one.size() == other.size()
                    ? Integer.compare(first(other), first(one))
                    : Integer.compare(one.size(), other.size()))
            .map(part -> centralBlock(network, location(first(part), width), width))
            .orElse(List.of());
  }

  /** The central block of the part that holds the given tile. */
  private static List<CityLocation> centralBlock(
      NetworkGraph network, CityLocation start, int width) {
    SupplyTree tree = new SupplyTree(network.connectedTo(view -> List.of(start)), network.source());
    List<Integer> tiles = tree.outward();
    int[] below = tree.countCutOff(tiles);
    // the block that leads into the largest part which the loss of each tile leaves
    int[] block = new int[below.length];
    int[] largest = new int[below.length];
    for (int tile : tiles) {
      block[tile] = tree.blockOf(tile);
      largest[tile] = tiles.size() - below[tile];
    }
    // the tiles that a tile reaches through one of its blocks stay together without it
    Map<Integer, Integer> parts = new HashMap<>();
    for (int tile : tiles.subList(1, tiles.size())) {
      int before = tree.dependsOn(tile);
      int part = parts.merge(tree.blockOf(tile), below[tile], Integer::sum);
      if (part > largest[before]) {
        largest[before] = part;
        block[before] = tree.blockOf(tile);
      }
    }
    int center =
        tiles.stream()
            .min((one, other) ->
                largest[one] == largest[other]
                    ? Integer.compare(one, other)
                    : Integer.compare(largest[one], largest[other]))
            .orElseThrow();
    return tiles.stream()
        .flatMapToInt(tile ->
            tree.blockOf(tile) == block[center]
                ? IntStream.of(tile, tree.dependsOn(tile))
                : IntStream.empty())
        .filter(tile -> tile != network.source())
        .distinct()
        .mapToObj(tile -> location(tile, width))
        .toList();
  }

  private static int first(Set<Integer> part) {
    return part.stream().mapToInt(Integer::intValue).min().orElseThrow();
  }

  private static CityLocation location(int tile, int width) {
    return new CityLocation(tile % width, tile / width);
  }
}
