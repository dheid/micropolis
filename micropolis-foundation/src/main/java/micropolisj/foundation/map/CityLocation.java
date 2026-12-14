// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.foundation.map;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

/** Coordinates of a location (x,y) in the city. */
@AllArgsConstructor
@EqualsAndHashCode
public final class CityLocation {
  /**
   * The X coordinate of this location. Increasing X coordinates correspond to East, and decreasing
   * X coordinates correspond to West.
   */
  @Getter @Setter private int x;

  /**
   * The Y coordinate of this location. Increasing Y coordinates correspond to South, and decreasing
   * Y coordinates correspond to North.
   */
  @Getter @Setter private int y;

  @Override
  public String toString() {
    return "(" + x + "," + y + ")";
  }
}
