package micropolisj.gameplay.route;

/**
 * A binary heap of cells in two arrays of a fixed size, the cheapest first. Cells of equal cost
 * come in the order of their index, so that the result never depends on the order of insertion.
 */
final class CostHeap {

  private final int[] costs;

  private final int[] cells;

  private int size;

  CostHeap(int capacity) {
    costs = new int[capacity];
    cells = new int[capacity];
  }

  void clear() {
    size = 0;
  }

  boolean isEmpty() {
    return size == 0;
  }

  void add(int cost, int cell) {
    int hole = size;
    size++;
    while (hole > 0) {
      int parent = (hole - 1) / 2;
      if (!isBefore(cost, cell, parent)) {
        break;
      }
      move(parent, hole);
      hole = parent;
    }
    costs[hole] = cost;
    cells[hole] = cell;
  }

  /** The cost of the cheapest entry. */
  int firstCost() {
    return costs[0];
  }

  /** Removes the cheapest entry and returns its cell. */
  int removeFirst() {
    int first = cells[0];
    size--;
    int cost = costs[size];
    int cell = cells[size];
    int hole = 0;
    int child = cheaperChild(hole);
    while (child < size && !isBefore(cost, cell, child)) {
      move(child, hole);
      hole = child;
      child = cheaperChild(hole);
    }
    costs[hole] = cost;
    cells[hole] = cell;
    return first;
  }

  /** The index of the cheaper child; not below the size when there is none. */
  private int cheaperChild(int parent) {
    int child = 2 * parent + 1;
    boolean right = child + 1 < size && isBefore(costs[child + 1], cells[child + 1], child);
    return right ? child + 1 : child;
  }

  private boolean isBefore(int cost, int cell, int entry) {
    return cost < costs[entry] || (cost == costs[entry] && cell < cells[entry]);
  }

  private void move(int from, int to) {
    costs[to] = costs[from];
    cells[to] = cells[from];
  }
}
