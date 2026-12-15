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

/** A power plant that may melt down, unless disasters are switched off. */
final class NuclearPowerPlant extends PowerPlant {

  /** One chance in this many per step, by game level from easy to hard. */
  private static final int[] MELTDOWN_ODDS = {30_000, 20_000, 10_000};

  private final CitySettings settings;

  NuclearPowerPlant(CityParts parts) {
    super(parts, CensusCounter.NUCLEAR_PLANT, NUCLEAR);
    settings = parts.getSettings();
  }

  @Override
  boolean meltsDown() {
    return !settings.getOptions().noDisasters()
        && getRandom().nextInt(MELTDOWN_ODDS[settings.getOptions().gameLevel()] + 1) == 0;
  }
}
