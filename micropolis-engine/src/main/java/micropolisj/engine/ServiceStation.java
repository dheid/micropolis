// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.engine;

/**
 * A station that covers its surroundings. Without power or road access it works half as well each.
 */
abstract class ServiceStation extends BuildingBehavior {

  private static final int REPAIR_INTERVAL = 8;
  private static final int SIZE = 3;

  /** Edge length in tiles of the sections of the coverage maps. */
  private static final int COVERAGE_SECTION = 8;

  private final TrafficGen traffic;
  private final CensusCounter counter;
  private final char center;

  ServiceStation(Micropolis city, CensusCounter counter, char center) {
    super(city);
    traffic = new TrafficGen(city);
    this.counter = counter;
    this.center = center;
  }

  @Override
  protected final void apply() {
    boolean powered = checkZonePower();
    count(counter);
    repairZoneEvery(REPAIR_INTERVAL, center, SIZE);

    int strength = powered ? fundedEffect() : fundedEffect() / 2;
    if (!traffic.findPerimeterRoad(getXpos(), getYpos())) {
      strength /= 2;
    }
    coverage()[getYpos() / COVERAGE_SECTION][getXpos() / COVERAGE_SECTION] += strength;
  }

  /** The effect that the funding of the service allows. */
  abstract int fundedEffect();

  /** The map to which the stations add their effect. */
  abstract int[][] coverage();
}
