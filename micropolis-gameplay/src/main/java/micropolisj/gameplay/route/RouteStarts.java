package micropolisj.gameplay.route;

import lombok.AccessLevel;
import lombok.Getter;

/** The cells a {@link RouteSearch} may start from; refilled for every search, never reallocated. */
public final class RouteStarts {

  private final int[] columns;

  private final int[] rows;

  /** The tiles people walk to each start. */
  private final int[] walks;

  @Getter(AccessLevel.PACKAGE)
  private int count;

  RouteStarts(int capacity) {
    columns = new int[capacity];
    rows = new int[capacity];
    walks = new int[capacity];
  }

  void clear() {
    count = 0;
  }

  void add(int x, int y) {
    add(x, y, 0);
  }

  /** Adds a start that people walk to first. */
  void add(int x, int y, int walkedTiles) {
    columns[count] = x;
    rows[count] = y;
    walks[count] = walkedTiles;
    count++;
  }

  boolean isEmpty() {
    return count == 0;
  }

  /** Whether no more starts fit. */
  boolean isFull() {
    return count == columns.length;
  }

  int columnOf(int start) {
    return columns[start];
  }

  int rowOf(int start) {
    return rows[start];
  }

  int walkOf(int start) {
    return walks[start];
  }
}
