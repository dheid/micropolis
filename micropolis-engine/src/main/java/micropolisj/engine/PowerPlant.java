// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.engine;

import static micropolisj.engine.map.TileConstants.POWERPLANT;

import micropolisj.engine.map.CityLocation;

/** A power plant: the source of a line of the power grid. */
class PowerPlant extends BuildingBehavior {

  private static final int REPAIR_INTERVAL = 8;
  private static final int SIZE = 4;

  private final CensusCounter counter;
  private final char center;

  PowerPlant(Micropolis city) {
    this(city, CensusCounter.COAL_PLANT, POWERPLANT);
  }

  PowerPlant(Micropolis city, CensusCounter counter, char center) {
    super(city);
    this.counter = counter;
    this.center = center;
  }

  @Override
  protected void apply() {
    checkZonePower();
    if (meltsDown()) {
      getCity().doMeltdown(getXpos(), getYpos());
      return;
    }

    count(counter);
    repairZoneEvery(REPAIR_INTERVAL, center, SIZE);
    getCity().getPowerPlants().add(new CityLocation(getXpos(), getYpos()));
  }

  /** Decides whether the plant is destroyed in this step. */
  boolean meltsDown() {
    return false;
  }
}
