// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.AIRPORT;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.sprite.SpriteSpawner;

/** A powered airport sends out planes and helicopters. */
final class Airport extends BuildingBehavior {

  private static final int REPAIR_INTERVAL = 8;
  private static final int SIZE = 6;
  private static final int PLANE_ODDS = 6;
  private static final int COPTER_ODDS = 13;

  private final SpriteSpawner spawner;

  Airport(CityParts parts) {
    super(parts);
    spawner = parts.getSpawner();
  }

  @Override
  protected void apply() {
    boolean powered = checkZonePower();
    count(CensusCounter.AIRPORT);
    if (powered) {
      count(CensusCounter.WORKING_AIRPORT);
    }
    repairZoneEvery(REPAIR_INTERVAL, AIRPORT, SIZE);

    if (powered) {
      if (getRandom().nextInt(PLANE_ODDS) == 0) {
        spawner.generatePlane(getXpos(), getYpos());
      }
      if (getRandom().nextInt(COPTER_ODDS) == 0) {
        spawner.generateCopter(getXpos(), getYpos());
      }
    }
  }
}
