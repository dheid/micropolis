package micropolisj.presentation.client.network;

import java.util.Set;
import java.util.concurrent.CompletableFuture;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jgrapht.Graph;
import org.jgrapht.alg.connectivity.BiconnectivityInspector;
import org.jgrapht.graph.DefaultEdge;

/** Finds the blocks of a graph with JGraphT, on a thread whose stack is deep enough for it. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class GraphBlocks {

  /**
   * JGraphT follows a path with one nested call per vertex, and a line that winds over the map has
   * thousands, which overflowed the usual stack of 1 MB with 6,050 tiles. A call took less than 1
   * KB there; the memory is only taken as far as the search gets.
   */
  private static final long STACK_BYTES_PER_VERTEX = 4096;

  private static final long LEAST_STACK_BYTES = 1L << 20;

  // PMD's rule is for web servers; only a thread of its own can have a deeper stack
  @SuppressWarnings("PMD.DoNotUseThreads")
  static Set<Graph<Integer, DefaultEdge>> find(Graph<Integer, DefaultEdge> graph) {
    long stackBytes = LEAST_STACK_BYTES + STACK_BYTES_PER_VERTEX * graph.vertexSet().size();
    return CompletableFuture.supplyAsync(
            () -> new BiconnectivityInspector<>(graph).getBlocks(),
            search -> new Thread(null, search, "network-blocks", stackBytes).start())
        .join();
  }
}
