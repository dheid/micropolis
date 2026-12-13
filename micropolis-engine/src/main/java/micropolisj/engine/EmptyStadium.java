// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.engine;

import static micropolisj.engine.map.TileConstants.FOOTBALLGAME1;
import static micropolisj.engine.map.TileConstants.FOOTBALLGAME2;
import static micropolisj.engine.map.TileConstants.FULLSTADIUM;
import static micropolisj.engine.map.TileConstants.STADIUM;

/** A stadium between games: with power, a game starts from time to time. */
final class EmptyStadium extends BuildingBehavior {

  private static final int REPAIR_INTERVAL = 16;
  private static final int GAME_INTERVAL = 32;

  EmptyStadium(Micropolis city) {
    super(city);
  }

  @Override
  protected void apply() {
    boolean powered = checkZonePower();
    count(CensusCounter.STADIUM);
    repairZoneEvery(REPAIR_INTERVAL, STADIUM, Zones.STADIUM_SIZE);

    if (powered && (getCity().getCityTime() + getXpos() + getYpos()) % GAME_INTERVAL == 0) {
      getZones().drawStadium(getXpos(), getYpos(), FULLSTADIUM);
      getCity().setTile(getXpos() + 1, getYpos(), FOOTBALLGAME1);
      getCity().setTile(getXpos() + 1, getYpos() + 1, FOOTBALLGAME2);
    }
  }
}
