// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.foundation.view;

/**
 * The values that the zone filter lets through, from {@code minimum} to {@code maximum}. As in the
 * original, a range whose minimum is above its maximum is switched off.
 */
public record ValueRange(int minimum, int maximum) {

  /** Whether the range is switched off, so that it lets every value through. */
  public boolean isOff() {
    return minimum > maximum;
  }
}
