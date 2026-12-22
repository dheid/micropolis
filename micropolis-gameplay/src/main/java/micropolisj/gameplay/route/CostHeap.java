package micropolisj.gameplay.route;

/**
 * A binary heap of cells in two arrays of a fixed size, the one with the cheapest estimate first,
 * of those the one with the cheapest cost. Cells of equal estimate and cost come in the order of
 * their index, so that the result never depends on the order of insertion.
 */
final class CostHeap {

  /** The estimate in the upper half, the cost in the lower one; both are not negative. */
  private final long[] keys;

  private final int[] cells;

  private int size;

  CostHeap(int capacity) {
    keys = new long[capacity];
    cells = new int[capacity];
  }

  void clear() {
    size = 0;
  }

  boolean isEmpty() {
    return size == 0;
  }

  void add(int estimate, int cost, int cell) {
    long key = ((long) estimate << Integer.SIZE) | cost;
    int hole = size;
    size++;
    while (hole > 0) {
      int parent = (hole - 1) / 2;
      if (!isBefore(key, cell, parent)) {
        break;
      }
      move(parent, hole);
      hole = parent;
    }
    keys[hole] = key;
    cells[hole] = cell;
  }

  /** The estimate of the first entry. */
  int firstEstimate() {
    return (int) (keys[0] >>> Integer.SIZE);
  }

  /** The cost of the first entry. */
  int firstCost() {
    return (int) keys[0];
  }

  /** Removes the first entry and returns its cell. */
  int removeFirst() {
    int first = cells[0];
    size--;
    long key = keys[size];
    int cell = cells[size];
    int hole = 0;
    int child = cheaperChild(hole);
    while (child < size && !isBefore(key, cell, child)) {
      move(child, hole);
      hole = child;
      child = cheaperChild(hole);
    }
    keys[hole] = key;
    cells[hole] = cell;
    return first;
  }

  /** The index of the cheaper child; not below the size when there is none. */
  private int cheaperChild(int parent) {
    int child = 2 * parent + 1;
    boolean right = child + 1 < size && isBefore(keys[child + 1], cells[child + 1], child);
    return right ? child + 1 : child;
  }

  private boolean isBefore(long key, int cell, int entry) {
    return key < keys[entry] || (key == keys[entry] && cell < cells[entry]);
  }

  private void move(int from, int to) {
    keys[to] = keys[from];
    cells[to] = cells[from];
  }
}
