package micropolisj.presentation.client.network;

import java.util.function.IntPredicate;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.TileView;
import org.jgrapht.Graph;
import org.jgrapht.graph.DefaultEdge;
import org.jgrapht.graph.SimpleGraph;

/**
 * Turns a network on a map into a graph: each tile is the vertex {@code y * width + x}, joined with
 * its neighbors to the north, east, south and west, as the engine hands on the power.
 */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class NetworkGraph {
  private final TileView map;
  private final IntPredicate carries;

  /** The vertex that stands for the whole source, next to each of its places. */
  int source() {
    return map.getWidth() * map.getHeight();
  }

  Graph<Integer, DefaultEdge> connectedTo(NetworkSource source) {
    Graph<Integer, DefaultEdge> graph = new SimpleGraph<>(DefaultEdge.class);
    int width = map.getWidth();
    for (int tile = 0; tile < source(); tile++) {
      if (carries.test(map.getTile(tile % width, tile / width))) {
        graph.addVertex(tile);
        if (tile % width > 0) {
          connect(graph, tile, tile - 1);
        }
        connect(graph, tile, tile - width);
      }
    }
    graph.addVertex(source());
    for (CityLocation place : source.placesOn(map)) {
      connect(graph, source(), place.getY() * width + place.getX());
    }
    return graph;
  }

  private static void connect(Graph<Integer, DefaultEdge> graph, int tile, int neighbor) {
    if (graph.containsVertex(neighbor)) {
      graph.addEdge(tile, neighbor);
    }
  }
}
