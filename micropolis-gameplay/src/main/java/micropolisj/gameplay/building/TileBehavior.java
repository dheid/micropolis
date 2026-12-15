// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.building;

import java.util.random.RandomGenerator;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.CityParts;

/** What one tile of the map does in a step of the simulation. */
public abstract class TileBehavior {
  @Getter(AccessLevel.PACKAGE)
  private final CityMap map;

  @Getter private final RandomGenerator random;

  @Getter private int xpos;

  @Getter private int ypos;

  @Getter @Setter private int tile;

  TileBehavior(CityParts parts) {
    map = parts.getMap();
    random = parts.getRandom();
  }

  public void processTile(int xpos, int ypos) {
    this.xpos = xpos;
    this.ypos = ypos;
    tile = map.getTile(xpos, ypos);
    apply();
  }

  /** Activate the tile identified by xpos and ypos properties. */
  protected abstract void apply();
}
