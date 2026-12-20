package micropolisj.gameplay.overlay;

import java.util.Arrays;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;

/** The stations added since the last clearing; only a city with many stations makes it grow. */
final class StationList implements Checkpointed {

  private static final int INITIAL_CAPACITY = 16;

  private int[] columns = new int[INITIAL_CAPACITY];
  private int[] rows = new int[INITIAL_CAPACITY];
  private int[] strengths = new int[INITIAL_CAPACITY];

  @Getter(AccessLevel.PACKAGE)
  private int size;

  void add(int xpos, int ypos, int strength) {
    reserve(size + 1);
    columns[size] = xpos;
    rows[size] = ypos;
    strengths[size] = strength;
    size++;
  }

  void clear() {
    size = 0;
  }

  int getColumn(int index) {
    return columns[index];
  }

  int getRow(int index) {
    return rows[index];
  }

  int getStrength(int index) {
    return strengths[index];
  }

  private void reserve(int wanted) {
    if (wanted > columns.length) {
      int capacity = Math.max(wanted, 2 * columns.length);
      columns = Arrays.copyOf(columns, capacity);
      rows = Arrays.copyOf(rows, capacity);
      strengths = Arrays.copyOf(strengths, capacity);
    }
  }

  @Override
  public void sync(StateCursor state) {
    size = state.syncCount(size);
    reserve(size);
    for (int i = 0; i < size; i++) {
      columns[i] = state.sync(columns[i]);
      rows[i] = state.sync(rows[i]);
      strengths[i] = state.sync(strengths[i]);
    }
  }
}
