// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.POWERPLANT;

import java.util.List;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.Disasters;

/** A power plant: the source of a line of the power grid. */
class PowerPlant extends BuildingBehavior {

  private static final int REPAIR_INTERVAL = 8;
  private static final int SIZE = 4;

  private final CensusCounter counter;
  private final char center;
  private final Disasters disasters;
  private final List<CityLocation> plants;

  PowerPlant(CityParts parts) {
    this(parts, CensusCounter.COAL_PLANT, POWERPLANT);
  }

  PowerPlant(CityParts parts, CensusCounter counter, char center) {
    super(parts);
    disasters = parts.getDisasters();
    plants = parts.getPowerGrid().getPlants();
    this.counter = counter;
    this.center = center;
  }

  @Override
  protected void apply() {
    checkZonePower();
    if (meltsDown()) {
      disasters.meltdownAt(getXpos(), getYpos());
      return;
    }

    count(counter);
    repairZoneEvery(REPAIR_INTERVAL, center, SIZE);
    plants.add(new CityLocation(getXpos(), getYpos()));
  }

  /** Decides whether the plant is destroyed in this step. */
  boolean meltsDown() {
    return false;
  }
}
