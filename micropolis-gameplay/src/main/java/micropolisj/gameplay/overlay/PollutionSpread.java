// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.overlay;

import micropolisj.foundation.timing.Wind;
import micropolisj.foundation.timing.WindDirection;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.setting.CityRule;

/** Spreads what the blocks of a city emit to their neighbors. */
final class PollutionSpread {

  private final CitySettings settings;

  /** Scratch of the Gaussian kernel and the drift, overwritten by each use, so it is no state. */
  private final OverlayGrid spare;

  PollutionSpread(CitySettings settings, int width, int height) {
    this.settings = settings;
    spare = new OverlayGrid(width, height, OverlayGrid.HALF);
  }

  /**
   * Smooths the emissions twice and, with their rule, lets the wind of the city time carry them one
   * block, the result ends in {@code emitted} again.
   */
  void spread(OverlayGrid emitted, OverlayGrid smoothed, int cityTime) {
    if (settings.has(CityRule.GAUSSIAN_POLLUTION)) {
      Smoothing.gaussian(emitted, spare, smoothed);
      Smoothing.gaussian(smoothed, spare, emitted);
    } else {
      Smoothing.diffuse(emitted, smoothed);
      Smoothing.diffuse(smoothed, emitted);
    }
    if (settings.has(CityRule.WIND_DRIFTS_POLLUTION)) {
      WindDirection wind = Wind.blowingAt(cityTime);
      spare.shiftFrom(emitted, wind.dx(), wind.dy());
      emitted.swap(spare);
    }
  }
}
