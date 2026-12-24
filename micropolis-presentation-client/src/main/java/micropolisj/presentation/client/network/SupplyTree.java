package micropolisj.presentation.client.network;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Queue;
import org.jgrapht.Graph;
import org.jgrapht.graph.DefaultEdge;

/**
 * Tells for each vertex of a graph which one it depends on: the last vertex before it that every
 * path from the source passes. So the loss of a vertex cuts off exactly those below it in this
 * tree.
 *
 * <p>It follows from the blocks of the graph, the largest parts that hold together after the loss
 * of any one vertex: whoever leaves the source enters each block through one vertex, on which the
 * others of the block depend.
 */
final class SupplyTree {
  private static final int NONE = -1;

  /** The vertices connected to the source without it, each one after the one it depends on. */
  private final List<Integer> order = new ArrayList<>();

  private final int[] parents;

  /**
   * The number of the block through which each vertex is reached, and its steps from the source.
   */
  private final int[] blocks;

  private final int[] depths;

  /**
   * @param graph vertices from 0 to the number of the source
   * @param source the vertex with the highest number
   */
  SupplyTree(Graph<Integer, DefaultEdge> graph, int source) {
    parents = new int[source + 1];
    Arrays.fill(parents, NONE);
    parents[source] = source;
    blocks = new int[source + 1];
    depths = new int[source + 1];
    Multimap<Integer, List<Integer>> blocksOf = blocksOf(graph);
    Queue<Integer> waiting = new ArrayDeque<>();
    waiting.add(source);
    int number = 0;
    while (!waiting.isEmpty()) {
      int entry = waiting.remove();
      for (List<Integer> block : blocksOf.get(entry)) {
        number++;
        for (int vertex : block) {
          if (parents[vertex] == NONE) {
            parents[vertex] = entry;
            blocks[vertex] = number;
            depths[vertex] = depths[entry] + 1;
            order.add(vertex);
            waiting.add(vertex);
          }
        }
        // its other vertices find it empty, instead of reading a large block once each
        block.clear();
      }
    }
  }

  /** The vertices connected to the source without it, each one after the one it depends on. */
  List<Integer> outward() {
    return Collections.unmodifiableList(order);
  }

  /** The vertex that the given one depends on, the source if on no other. */
  int dependsOn(int vertex) {
    return parents[vertex];
  }

  /** A number that vertices share which the one they depend on reaches through the same block. */
  int blockOf(int vertex) {
    return blocks[vertex];
  }

  /**
   * The last vertex that every path from the source to any of the given ones passes, which may be
   * one of them; the source if there is none. Vertices without a path to the source are left out.
   */
  int lastOnAllWaysTo(List<Integer> vertices) {
    int source = parents.length - 1;
    int shared = NONE;
    for (int vertex : vertices) {
      if (parents[vertex] != NONE) {
        shared = shared == NONE ? vertex : meet(shared, vertex);
      }
    }
    return shared == NONE ? source : shared;
  }

  private int meet(int one, int other) {
    int first = one;
    int second = other;
    while (first != second) {
      if (depths[first] >= depths[second]) {
        first = parents[first];
      } else {
        second = parents[second];
      }
    }
    return first;
  }

  /**
   * How many of the counted vertices each vertex cuts off from the source, itself included. A
   * vertex may be counted several times.
   */
  int[] countCutOff(List<Integer> counted) {
    int[] cutOff = new int[parents.length];
    for (int vertex : counted) {
      cutOff[vertex]++;
    }
    for (int vertex : order.reversed()) {
      cutOff[parents[vertex]] += cutOff[vertex];
    }
    return cutOff;
  }

  /**
   * The blocks of each vertex. {@code BiconnectivityInspector.getBlocks(vertex)} would hash each
   * whole block once for each of its vertices.
   */
  private static Multimap<Integer, List<Integer>> blocksOf(Graph<Integer, DefaultEdge> graph) {
    Multimap<Integer, List<Integer>> blocksOf = ArrayListMultimap.create();
    for (Graph<Integer, DefaultEdge> block : GraphBlocks.find(graph)) {
      List<Integer> vertices = sorted(block);
      for (Integer vertex : vertices) {
        blocksOf.put(vertex, vertices);
      }
    }
    return blocksOf;
  }

  /** Sorted, so that the order of the result does not depend on a hash set. */
  private static List<Integer> sorted(Graph<Integer, DefaultEdge> block) {
    List<Integer> vertices = new ArrayList<>(block.vertexSet());
    vertices.sort(null);
    return vertices;
  }
}
