// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.setting;

/** Difficulty levels and the values that depend on them. */
public final class GameLevel {
  public static final int MIN_LEVEL = 0;
  public static final int MAX_LEVEL = 2;

  // prevent this class from being instantiated
  private GameLevel() {}

  public static boolean isValid(int lev) {
    return lev >= MIN_LEVEL && lev <= MAX_LEVEL;
  }

  public static int getStartingFunds(int lev) {
    return switch (lev) {
      case 0 -> 20_000;
      case 1 -> 10_000;
      case 2 -> 5000;
      default -> throw unexpected(lev);
    };
  }

  public static double getIndustryGrowthFactor(int lev) {
    return switch (lev) {
      case 0 -> 1.2;
      case 1 -> 1.1;
      case 2 -> 0.98;
      default -> throw unexpected(lev);
    };
  }

  private static IllegalArgumentException unexpected(int lev) {
    return new IllegalArgumentException("unexpected game level: " + lev);
  }
}
