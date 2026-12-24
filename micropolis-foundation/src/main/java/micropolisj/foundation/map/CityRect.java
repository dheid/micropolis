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
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Specifies a rectangular area in the city's coordinate space. This class is functionally
 * equivalent to Java AWT's Rectangle class, but is portable to Java editions that do not contain
 * AWT.
 */
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public final class CityRect {
  /** The X coordinate of the upper-left corner of the rectangle. */
  @Getter @Setter private int x;

  /** The Y coordinate of the upper-left corner of the rectangle. */
  @Getter @Setter private int y;

  /** The width of the rectangle. */
  @Getter @Setter private int width;

  /** The height of the rectangle. */
  @Getter @Setter private int height;

  /**
   * The straight line, horizontal or vertical, that comes closest to the way between two places.
   */
  public static CityRect lineBetween(CityLocation from, CityLocation dest) {
    int width = Math.abs(dest.getX() - from.getX());
    int height = Math.abs(dest.getY() - from.getY());
    return width >= height
        ? new CityRect(Math.min(from.getX(), dest.getX()), from.getY(), width + 1, 1)
        : new CityRect(from.getX(), Math.min(from.getY(), dest.getY()), 1, height + 1);
  }

  @Override
  public String toString() {
    return "[" + x + "," + y + "," + width + "x" + height + "]";
  }
}
