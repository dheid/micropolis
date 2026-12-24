// This file is part of MicropolisJ.
// Copyright (C) 2026 MicropolisJ contributors
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay;

import static micropolisj.foundation.map.TileConstants.HOUSE;
import static micropolisj.foundation.map.TileConstants.POWERPLANT;

import micropolisj.gameplay.overlay.OverlayScans;

/** A house whose land value falls once a power plant stands in its cell. */
public final class PollutedHouse {

  public static final int X = 32;
  public static final int Y = 32;

  private PollutedHouse() {}

  /** Builds the house and closes a year, which remembers its land value. */
  public static void settle(CityParts parts) {
    parts.getMap().setTile(X, Y, HOUSE);
    OverlayScans scans = parts.getScans();
    scans.scanLand(0);
    scans.scanLand(48);
  }

  /** Pollutes the cell, so that the scans of the next year rate it lower. */
  public static void pollute(CityParts parts) {
    parts.getMap().setTile(X + 1, Y, POWERPLANT);
    parts.getScans().scanLand(49);
  }

  /** The count of falling years of the house. */
  public static int fallingYears(CityParts parts) {
    return parts.getScans().getLandValueDecline().valueAt(X, Y);
  }
}
