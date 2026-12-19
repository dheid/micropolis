// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.foundation.view;

/** An overlay with one value everywhere. */
record UniformOverlay(int value) implements OverlayView {
  @Override
  public int getCellSize() {
    return 1;
  }

  @Override
  public int getColumns() {
    return 1;
  }

  @Override
  public int getRows() {
    return 1;
  }

  @Override
  public int cellAt(int column, int row) {
    return value;
  }

  @Override
  public int valueAt(int xpos, int ypos) {
    return value;
  }
}
