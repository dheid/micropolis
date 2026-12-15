// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.setting;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Lists the simulation speeds available. Contains properties identifying how often the animation
 * timer fires, and how many animation steps are fired at each interval. Note: for every 2 animation
 * steps, one simulation step is triggered.
 *
 * <p>The ordinal of a speed is stored in save files, so new speeds are appended at the end.
 */
@RequiredArgsConstructor
public enum Speed {
  PAUSED(999, 0),
  SLOW(625, 1), // one sim step every 1250 ms
  NORMAL(125, 1), // one sim step every 250 ms
  FAST(25, 1), // one sim step every 50 ms
  SUPER_FAST(25, 5), // one sim step every 10 ms
  // Original "Super Slow" delay of 500 ms, scaled by the factor 5 that Normal and Fast use
  SUPER_SLOW(2500, 1);

  /** The animation speed, expressed as an interval in milliseconds. */
  @Getter private final int animationDelay;

  /** For faster speeds, how many simulation steps should occur for every update to the screen. */
  @Getter private final int simStepsPerUpdate;
}
