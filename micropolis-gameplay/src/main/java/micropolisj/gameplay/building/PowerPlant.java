// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.POWERPLANT;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.Disasters;
import micropolisj.gameplay.PowerGrid;

/** A power plant: the source of a line of the power grid. */
class PowerPlant extends BuildingBehavior {

  private static final int REPAIR_INTERVAL = 8;
  private static final int SIZE = 4;

  private final CensusCounter counter;
  private final char center;
  private final Disasters disasters;
  private final PowerGrid grid;

  PowerPlant(CityParts parts) {
    this(parts, CensusCounter.COAL_PLANT, POWERPLANT);
  }

  PowerPlant(CityParts parts, CensusCounter counter, char center) {
    super(parts);
    disasters = parts.getDisasters();
    grid = parts.getPowerGrid();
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
    grid.addPlant(getXpos(), getYpos());
  }

  /** Decides whether the plant is destroyed in this step. */
  boolean meltsDown() {
    return false;
  }
}
