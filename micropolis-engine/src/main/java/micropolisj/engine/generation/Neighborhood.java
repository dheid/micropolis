// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.engine.generation;

import micropolisj.engine.Micropolis;

/** Tells which of the four orthogonal neighbors of a tile are of a kind. */
final class Neighborhood {
  private static final int[] DX = {-1, 0, 1, 0};
  private static final int[] DY = {0, 1, 0, -1};

  private Neighborhood() {}

  /** Returns a bit per neighbor: west 8, south 4, east 2, north 1. */
  static int mask(Micropolis engine, int x, int y, TileKind kind) {
    int bits = 0;
    for (int z = 0; z < DX.length; z++) {
      bits <<= 1;
      int neighborX = x + DX[z];
      int neighborY = y + DY[z];
      if (engine.testBounds(neighborX, neighborY) && kind.test(neighborX, neighborY)) {
        bits |= 1;
      }
    }
    return bits;
  }
}
