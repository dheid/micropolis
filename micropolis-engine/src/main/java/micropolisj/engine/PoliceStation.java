// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.engine;

import static micropolisj.engine.map.TileConstants.POLICESTATION;

/** The police station. */
final class PoliceStation extends ServiceStation {

  PoliceStation(Micropolis city) {
    super(city, CensusCounter.POLICE_STATION, POLICESTATION);
  }

  @Override
  int fundedEffect() {
    return getCity().getBudget().getPoliceEffect();
  }

  @Override
  StationCoverage coverage() {
    return getCity().getPoliceCoverage();
  }
}
