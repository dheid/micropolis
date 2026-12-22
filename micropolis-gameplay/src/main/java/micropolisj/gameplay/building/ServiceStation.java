// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.building;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.overlay.StationCoverage;
import micropolisj.gameplay.route.TripRoads;

/**
 * A station that covers its surroundings. Without power or road access it works half as well each.
 */
abstract class ServiceStation extends BuildingBehavior {

  private static final int REPAIR_INTERVAL = 8;
  private static final int SIZE = 3;

  private final TripRoads roads;
  private final CensusCounter counter;
  private final char center;

  /** The coverage to which the stations add their effect. */
  private final StationCoverage coverage;

  ServiceStation(CityParts parts, CensusCounter counter, char center, StationCoverage coverage) {
    super(parts);
    roads = new TripRoads(parts.getMap());
    this.coverage = coverage;
    this.counter = counter;
    this.center = center;
  }

  @Override
  protected final void apply() {
    boolean powered = checkZonePower();
    count(counter);
    repairZoneEvery(REPAIR_INTERVAL, center, SIZE);

    int strength = powered ? fundedEffect() : fundedEffect() / 2;
    if (roads.startAround(getXpos(), getYpos()) < 0) {
      strength /= 2;
    }
    coverage.addStation(getXpos(), getYpos(), strength);
  }

  /** The effect that the funding of the service allows. */
  abstract int fundedEffect();
}
