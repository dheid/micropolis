// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.generation;

/** The eight directions, clockwise from north, in which the generator wanders over the map. */
final class Compass {
  private static final int[] STEP_X = {0, 1, 1, 1, 0, -1, -1, -1};
  private static final int[] STEP_Y = {-1, -1, 0, 1, 1, 1, 0, -1};
  private static final int LAST_DIRECTION = 7;

  private Compass() {}

  static int stepX(int direction) {
    return STEP_X[direction & LAST_DIRECTION];
  }

  static int stepY(int direction) {
    return STEP_Y[direction & LAST_DIRECTION];
  }
}
