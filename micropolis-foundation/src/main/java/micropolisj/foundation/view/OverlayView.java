// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.foundation.view;

/**
 * Read-only view of an overlay: one value for each square section of the city, for example its
 * pollution.
 */
public interface OverlayView {

  /** Edge length of a section in tiles. */
  int getCellSize();

  int getColumns();

  int getRows();

  /** The value of the section in this column and row. */
  int cellAt(int column, int row);

  /** The value of the section that contains this tile. */
  int valueAt(int xpos, int ypos);
}
