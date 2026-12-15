// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.tool;

import static micropolisj.foundation.map.TileConstants.CLEAR;

import java.util.Arrays;
import lombok.Getter;

/** The tiles a tool changes, in a grid that grows around the origin as needed. */
final class PreviewTiles {
  private static final short[][] NO_TILES = new short[0][0];

  @Getter private int offsetX;
  @Getter private int offsetY;
  @Getter private short[][] tiles = NO_TILES;

  int get(int dx, int dy) {
    return inRange(dx, dy) ? tiles[offsetY + dy][offsetX + dx] : CLEAR;
  }

  void set(int dx, int dy, int tileValue) {
    expandTo(dx, dy);
    tiles[offsetY + dy][offsetX + dx] = (short) tileValue;
  }

  int getWidth() {
    return tiles.length == 0 ? 0 : tiles[0].length;
  }

  int getHeight() {
    return tiles.length;
  }

  private boolean inRange(int dx, int dy) {
    return offsetY + dy >= 0
        && offsetY + dy < getHeight()
        && offsetX + dx >= 0
        && offsetX + dx < getWidth();
  }

  private void expandTo(int dx, int dy) {
    if (tiles.length == 0) {
      tiles = new short[][] {clearRow(1)};
      offsetX = -dx;
      offsetY = -dy;
      return;
    }
    expandColumns(dx);
    expandRows(dy);
  }

  /** Widens each existing row so that it reaches column {@code dx}. */
  private void expandColumns(int dx) {
    int column = offsetX + dx;
    int width = tiles[0].length;
    if (column >= width) {
      widenRows(column + 1, 0);
    } else if (column < 0) {
      widenRows(width - column, -column);
      offsetX -= column;
    }
  }

  private void widenRows(int newWidth, int shift) {
    for (int i = 0; i < tiles.length; i++) {
      tiles[i] = widen(tiles[i], newWidth, shift);
    }
  }

  private static short[] widen(short[] row, int newWidth, int shift) {
    short[] wider = clearRow(newWidth);
    System.arraycopy(row, 0, wider, shift, row.length);
    return wider;
  }

  private static short[] clearRow(int width) {
    short[] row = new short[width];
    Arrays.fill(row, CLEAR);
    return row;
  }

  /** Adds rows so that row {@code dy} exists. */
  private void expandRows(int dy) {
    int row = offsetY + dy;
    if (row >= tiles.length) {
      addRows(row + 1 - tiles.length, 0);
    } else if (row < 0) {
      addRows(-row, -row);
      offsetY -= row;
    }
  }

  private void addRows(int added, int shift) {
    int width = tiles[0].length;
    short[][] newTiles = new short[tiles.length + added][];
    System.arraycopy(tiles, 0, newTiles, shift, tiles.length);
    for (int i = 0; i < newTiles.length; i++) {
      if (newTiles[i] == null) {
        newTiles[i] = clearRow(width);
      }
    }
    tiles = newTiles;
  }
}
