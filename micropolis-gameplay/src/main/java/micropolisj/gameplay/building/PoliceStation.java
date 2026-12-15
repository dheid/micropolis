// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.POLICESTATION;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.economy.CityBudget;

/** The police station. */
final class PoliceStation extends ServiceStation {

  private final CityBudget budget;

  PoliceStation(CityParts parts) {
    super(parts, CensusCounter.POLICE_STATION, POLICESTATION, parts.getScans().getPoliceCoverage());
    budget = parts.getFinances().getBudget();
  }

  @Override
  int fundedEffect() {
    return budget.getPoliceEffect();
  }
}
