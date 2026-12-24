// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.overlay;

import java.util.Arrays;
import lombok.Getter;
import micropolisj.foundation.view.OverlayView;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;

/** The values of an overlay and its scale. Coordinates are tiles unless a method says otherwise. */
public final class OverlayGrid implements OverlayView, Checkpointed {

  static final int HALF = 2;
  static final int QUARTER = 4;
  static final int EIGHTH = 8;

  @Getter private final int cellSize;
  private int[][] cells;

  OverlayGrid(int cityWidth, int cityHeight, int cellSize) {
    this.cellSize = cellSize;
    cells = new int[(cityHeight + cellSize - 1) / cellSize][(cityWidth + cellSize - 1) / cellSize];
  }

  @Override
  public int getColumns() {
    return cells[0].length;
  }

  @Override
  public int getRows() {
    return cells.length;
  }

  @Override
  public int cellAt(int column, int row) {
    return cells[row][column];
  }

  @Override
  public int valueAt(int xpos, int ypos) {
    return cells[ypos / cellSize][xpos / cellSize];
  }

  public void setCell(int column, int row, int value) {
    cells[row][column] = value;
  }

  void setValue(int xpos, int ypos, int value) {
    cells[ypos / cellSize][xpos / cellSize] = value;
  }

  void add(int xpos, int ypos, int amount) {
    cells[ypos / cellSize][xpos / cellSize] += amount;
  }

  void clear() {
    for (int[] row : cells) {
      Arrays.fill(row, 0);
    }
  }

  void copyFrom(OverlayGrid source) {
    for (int row = 0; row < cells.length; row++) {
      System.arraycopy(source.cells[row], 0, cells[row], 0, cells[row].length);
    }
  }

  /**
   * Takes over the values of a grid of the same size, moved by {@code dx} columns and {@code dy}
   * rows. Cells without a source become 0, values moved beyond the edge are lost.
   */
  void shiftFrom(OverlayGrid source, int dx, int dy) {
    clear();
    for (int row = 0; row < cells.length; row++) {
      for (int column = 0; column < cells[row].length; column++) {
        int fromRow = row - dy;
        int fromColumn = column - dx;
        if (fromRow >= 0
            && fromRow < cells.length
            && fromColumn >= 0
            && fromColumn < getColumns()) {
          cells[row][column] = source.cells[fromRow][fromColumn];
        }
      }
    }
  }

  /** Exchanges the values with a grid of the same size, so that smoothing needs no new arrays. */
  void swap(OverlayGrid other) {
    int[][] previous = cells;
    cells = other.cells;
    other.cells = previous;
  }

  @Override
  public void sync(StateCursor state) {
    for (int[] row : cells) {
      state.syncAll(row);
    }
  }
}
