// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.NUCLEAR;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.overlay.StationCoverage;
import micropolisj.gameplay.setting.CityRule;

/** A power plant that may melt down, unless disasters are switched off. */
final class NuclearPowerPlant extends PowerPlant {

  /** One chance in this many per step, by game level from easy to hard. */
  private static final int[] MELTDOWN_ODDS = {30_000, 20_000, 10_000};

  private final CitySettings settings;
  private final CityParts parts;

  NuclearPowerPlant(CityParts parts) {
    super(parts, CensusCounter.NUCLEAR_PLANT, NUCLEAR);
    settings = parts.getSettings();
    this.parts = parts;
  }

  @Override
  boolean meltsDown() {
    return !settings.getOptions().noDisasters()
        && !isProtected()
        && getRandom().nextInt(MELTDOWN_ODDS[settings.getOptions().gameLevel()] + 1) == 0;
  }

  /** With the rule PROTECTED_REACTORS, good fire coverage at the center rules out a meltdown. */
  private boolean isProtected() {
    return settings.has(CityRule.PROTECTED_REACTORS)
        && parts.getScans().getFireCoverage().getCoverage().valueAt(getXpos(), getYpos())
            > StationCoverage.GOOD_COVERAGE;
  }
}
