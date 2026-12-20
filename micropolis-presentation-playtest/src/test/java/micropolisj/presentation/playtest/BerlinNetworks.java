package micropolisj.presentation.playtest;

import java.awt.Point;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Groups of neighbouring tiles. */
final class BerlinNetworks {

  private BerlinNetworks() {}

  static List<Set<Point>> groupsOf(Set<Point> tiles) {
    Set<Point> left = new HashSet<>(tiles);
    List<Set<Point>> networks = new ArrayList<>();
    while (!left.isEmpty()) {
      networks.add(takeNetwork(left, left.iterator().next()));
    }
    return networks;
  }

  /** Removes the tiles connected to {@code start} from {@code left} and returns them. */
  private static Set<Point> takeNetwork(Set<Point> left, Point start) {
    Set<Point> network = new HashSet<>();
    Deque<Point> open = new ArrayDeque<>(List.of(start));
    while (!open.isEmpty()) {
      Point tile = open.pop();
      if (left.remove(tile)) {
        network.add(tile);
        addNeighbours(open, tile);
      }
    }
    return network;
  }

  private static void addNeighbours(Deque<Point> open, Point tile) {
    open.add(new Point(tile.x + 1, tile.y));
    open.add(new Point(tile.x - 1, tile.y));
    open.add(new Point(tile.x, tile.y + 1));
    open.add(new Point(tile.x, tile.y - 1));
  }
}
