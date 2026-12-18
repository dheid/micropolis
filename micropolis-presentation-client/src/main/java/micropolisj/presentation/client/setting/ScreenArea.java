// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.setting;

/**
 * A rectangle on the desktop in pixels: the usable area of a screen or the bounds of a window,
 * without the types of a UI toolkit, so that the placement of the window is decided here.
 */
public record ScreenArea(int x, int y, int width, int height) {

  /** Whether the other area lies completely inside this one. */
  public boolean contains(ScreenArea other) {
    return other.x >= x
        && other.y >= y
        && (long) other.x + other.width <= (long) x + width
        && (long) other.y + other.height <= (long) y + height;
  }
}
