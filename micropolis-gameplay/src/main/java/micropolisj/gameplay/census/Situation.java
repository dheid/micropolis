// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.census;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CensusView;
import micropolisj.gameplay.CityCondition;
import micropolisj.gameplay.economy.CityBudget;

/** Everything an {@link Advice} is judged by. */
record Situation(CensusView census, CityBudget budget, Demand demand, CityCondition city) {

  int zoneCount() {
    return census.get(CensusCounter.RESIDENTIAL_ZONE)
        + census.get(CensusCounter.COMMERCIAL_ZONE)
        + census.get(CensusCounter.INDUSTRIAL_ZONE);
  }

  boolean hasNo(CensusCounter first, CensusCounter... others) {
    int count = census.get(first);
    for (CensusCounter other : others) {
      count += census.get(other);
    }
    return count == 0;
  }

  /** Less than 70 % of the zones have power. */
  boolean isBlackout() {
    int powered = census.get(CensusCounter.POWERED_ZONE);
    int zones = census.get(CensusCounter.UNPOWERED_ZONE) + powered;
    return zones != 0 && (double) powered / zones < 0.7;
  }
}
