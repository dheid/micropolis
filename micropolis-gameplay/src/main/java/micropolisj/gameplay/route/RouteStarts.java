package micropolisj.gameplay.route;

import lombok.AccessLevel;
import lombok.Getter;

/** The cells a {@link RouteSearch} may start from; refilled for every search, never reallocated. */
public final class RouteStarts {

  private final int[] columns;

  private final int[] rows;

  @Getter(AccessLevel.PACKAGE)
  private int count;

  RouteStarts(int capacity) {
    columns = new int[capacity];
    rows = new int[capacity];
  }

  void clear() {
    count = 0;
  }

  void add(int x, int y) {
    columns[count] = x;
    rows[count] = y;
    count++;
  }

  boolean isEmpty() {
    return count == 0;
  }

  int columnOf(int start) {
    return columns[start];
  }

  int rowOf(int start) {
    return rows[start];
  }
}
