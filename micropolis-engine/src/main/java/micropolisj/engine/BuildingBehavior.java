// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.engine;

import lombok.AccessLevel;
import lombok.Getter;

/** Base of the behaviors of buildings, which are zones of several tiles around a center. */
abstract class BuildingBehavior extends TileBehavior {

  @Getter(AccessLevel.PACKAGE)
  private final Zones zones;

  BuildingBehavior(Micropolis city) {
    super(city);
    zones = new Zones(city);
  }

  final void count(CensusCounter counter) {
    count(counter, 1);
  }

  final void count(CensusCounter counter, int amount) {
    getCity().getCounting().add(counter, amount);
  }

  /** Switches the zone on or off as the power grid says and counts it accordingly. */
  final boolean checkZonePower() {
    boolean powered = zones.updatePower(getXpos(), getYpos(), getTile());
    count(powered ? CensusCounter.POWERED_ZONE : CensusCounter.UNPOWERED_ZONE);
    return powered;
  }

  /** Repairs the zone if the city time is a multiple of {@code interval}. */
  final void repairZoneEvery(int interval, char zoneCenter, int zoneSize) {
    if (getCity().getCityTime() % interval == 0) {
      zones.repair(getXpos(), getYpos(), zoneCenter, zoneSize);
    }
  }

  /** Replaces this zone by the one with the center tile {@code base}, if the ground allows it. */
  final void zonePlop(int base) {
    if (zones.plop(getXpos(), getYpos(), base)) {
      setTile(getCity().getTile(getXpos(), getYpos()));
      zones.updatePower(getXpos(), getYpos(), getTile());
    }
  }
}
