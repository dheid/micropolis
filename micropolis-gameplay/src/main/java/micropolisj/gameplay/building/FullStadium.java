// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.STADIUM;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityParts;

/** A stadium during a game, which ends after some time. */
final class FullStadium extends BuildingBehavior {

  private static final int GAME_END_INTERVAL = 8;

  FullStadium(CityParts parts) {
    super(parts);
  }

  @Override
  protected void apply() {
    boolean powered = checkZonePower();
    count(CensusCounter.STADIUM);
    if (powered) {
      count(CensusCounter.WORKING_STADIUM);
    }
    if ((getCityTime() + getXpos() + getYpos()) % GAME_END_INTERVAL == 0) {
      getZones().drawStadium(getXpos(), getYpos(), STADIUM);
    }
  }
}
