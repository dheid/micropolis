// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.engine;

import static micropolisj.engine.map.TileConstants.PORT;

/** A powered seaport sends out a ship when none is under way. */
final class Seaport extends BuildingBehavior {

  private static final int REPAIR_INTERVAL = 16;
  private static final int SIZE = 4;

  Seaport(Micropolis city) {
    super(city);
  }

  @Override
  protected void apply() {
    boolean powered = checkZonePower();
    count(CensusCounter.SEAPORT);
    repairZoneEvery(REPAIR_INTERVAL, PORT, SIZE);

    if (powered && !getCity().hasSprite(SpriteKind.SHI)) {
      getCity().generateShip();
    }
  }
}
