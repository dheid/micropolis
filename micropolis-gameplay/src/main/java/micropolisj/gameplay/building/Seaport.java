// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.PORT;

import micropolisj.foundation.map.Waterfront;
import micropolisj.foundation.view.SpriteKind;
import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.sprite.SpriteSpawner;
import micropolisj.gameplay.sprite.Sprites;

/** A powered seaport sends out a ship when none is under way. */
final class Seaport extends BuildingBehavior {

  private static final int REPAIR_INTERVAL = 16;
  private static final int SIZE = 4;

  private final Sprites sprites;
  private final SpriteSpawner spawner;

  Seaport(CityParts parts) {
    super(parts);
    sprites = parts.getSprites();
    spawner = parts.getSpawner();
  }

  @Override
  protected void apply() {
    boolean powered = checkZonePower();
    count(CensusCounter.SEAPORT);
    if (powered) {
      count(CensusCounter.WORKING_SEAPORT);
    }
    // counted whatever the rule says, so that switching it counts at once
    if (Waterfront.touches(getMap(), getXpos() - 1, getYpos() - 1, SIZE)) {
      count(CensusCounter.COASTAL_SEAPORT);
    }
    repairZoneEvery(REPAIR_INTERVAL, PORT, SIZE);

    if (powered && !sprites.has(SpriteKind.SHI)) {
      spawner.generateShip();
    }
  }
}
