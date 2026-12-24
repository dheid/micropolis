package micropolisj.presentation.client.minimap;

import micropolisj.foundation.view.OverlayView;

/** An overlay of 60 by 50 sections of 2 by 2 tiles, whose values a test changes. */
final class GridOverlay implements OverlayView {
  private static final int CELL = 2;
  private static final int COLUMNS = 60;
  private static final int ROWS = 50;

  private final int[] values = new int[COLUMNS * ROWS];

  /** Sets the value of the section that contains this tile. */
  void set(int xpos, int ypos, int value) {
    values[ypos / CELL * COLUMNS + xpos / CELL] = value;
  }

  @Override
  public int getCellSize() {
    return CELL;
  }

  @Override
  public int getColumns() {
    return COLUMNS;
  }

  @Override
  public int getRows() {
    return ROWS;
  }

  @Override
  public int cellAt(int column, int row) {
    return values[row * COLUMNS + column];
  }

  @Override
  public int valueAt(int xpos, int ypos) {
    return cellAt(xpos / CELL, ypos / CELL);
  }
}
