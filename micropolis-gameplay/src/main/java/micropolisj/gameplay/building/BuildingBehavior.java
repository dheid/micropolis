// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.building;

import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.SimulationClock;
import micropolisj.gameplay.Zones;
import micropolisj.gameplay.census.Census;

/** Base of the behaviors of buildings, which are zones of several tiles around a center. */
public abstract class BuildingBehavior extends TileBehavior {

  @Getter(AccessLevel.PACKAGE)
  private final Zones zones;

  @Getter(AccessLevel.PACKAGE)
  private final Census census;

  private final SimulationClock clock;

  protected BuildingBehavior(CityParts parts) {
    super(parts);
    zones = parts.getZones();
    census = parts.getCensus();
    clock = parts.getClock();
  }

  final int getCityTime() {
    return clock.getCityTime();
  }

  protected final void count(CensusCounter counter) {
    count(counter, 1);
  }

  final void count(CensusCounter counter, int amount) {
    census.add(counter, amount);
  }

  /** Switches the zone on or off as the power grid says and counts it accordingly. */
  protected final boolean checkZonePower() {
    boolean powered = zones.updatePower(getXpos(), getYpos(), getTile());
    count(powered ? CensusCounter.POWERED_ZONE : CensusCounter.UNPOWERED_ZONE);
    return powered;
  }

  /** Repairs the zone if the city time is a multiple of {@code interval}. */
  protected final void repairZoneEvery(int interval, char zoneCenter, int zoneSize) {
    if (getCityTime() % interval == 0) {
      zones.repair(getXpos(), getYpos(), zoneCenter, zoneSize);
    }
  }

  /** Replaces this zone by the one with the center tile {@code base}, if the ground allows it. */
  final void zonePlop(int base) {
    if (zones.plop(getXpos(), getYpos(), base)) {
      setTile(getMap().getTile(getXpos(), getYpos()));
      zones.updatePower(getXpos(), getYpos(), getTile());
    }
  }
}
