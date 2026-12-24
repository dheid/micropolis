package micropolisj.gameplay.census;

import micropolisj.foundation.view.OverlayView;

/** A hand-made overlay with cells of 2 by 2 tiles, such as the falling years of the land value. */
public final class CountGrid implements OverlayView {

  private static final int CELL_SIZE = 2;

  private final int columns;
  private final int rows;
  private final int[] counts;

  public CountGrid(int columns, int rows) {
    this.columns = columns;
    this.rows = rows;
    counts = new int[columns * rows];
  }

  /** Gives every cell of the rectangle the count. */
  public void fill(int column, int row, int width, int height, int count) {
    for (int x = column; x < column + width; x++) {
      for (int y = row; y < row + height; y++) {
        counts[y * columns + x] = count;
      }
    }
  }

  @Override
  public int getCellSize() {
    return CELL_SIZE;
  }

  @Override
  public int getColumns() {
    return columns;
  }

  @Override
  public int getRows() {
    return rows;
  }

  @Override
  public int cellAt(int column, int row) {
    return counts[row * columns + column];
  }

  @Override
  public int valueAt(int xpos, int ypos) {
    return cellAt(xpos / CELL_SIZE, ypos / CELL_SIZE);
  }
}
