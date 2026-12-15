// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.FIRESTATION;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.economy.CityBudget;

/** The fire station. */
final class FireStation extends ServiceStation {

  private final CityBudget budget;

  FireStation(CityParts parts) {
    super(parts, CensusCounter.FIRE_STATION, FIRESTATION, parts.getScans().getFireCoverage());
    budget = parts.getFinances().getBudget();
  }

  @Override
  int fundedEffect() {
    return budget.getFireEffect();
  }
}
