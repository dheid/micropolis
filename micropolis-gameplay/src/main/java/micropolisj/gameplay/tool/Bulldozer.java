// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.tool;

import static micropolisj.foundation.map.TileConstants.CLEAR;
import static micropolisj.foundation.map.TileConstants.DIRT;
import static micropolisj.foundation.map.TileConstants.RADTILE;
import static micropolisj.foundation.map.TileConstants.RIVER;
import static micropolisj.foundation.map.TileConstants.TINYEXP;
import static micropolisj.foundation.map.TileConstants.getZoneSizeFor;
import static micropolisj.foundation.map.TileConstants.isOverWater;
import static micropolisj.foundation.map.TileConstants.isRadioactive;
import static micropolisj.foundation.map.TileConstants.isZoneCenter;

import micropolisj.foundation.map.CityDimension;
import micropolisj.foundation.map.CityRect;
import micropolisj.gameplay.event.Sound;
import micropolisj.gameplay.setting.CityRule;

class Bulldozer extends ToolStroke {
  /** Stadium, seaport, airport and power plants; zones and stations are three tiles wide. */
  private static final int LARGE_BUILDING_WIDTH = 4;

  /** Buildings covering at least this many tiles explode with a deeper sound. */
  private static final int MEDIUM_BUILDING_AREA = 16;

  /** Buildings covering at least this many tiles explode with both sounds. */
  private static final int HUGE_BUILDING_AREA = 36;

  /** The price of clearing one radioactive tile: ten road tiles, as much as it cost to build. */
  private static final int DECONTAMINATION_COST = 100;

  Bulldozer(ToolTarget target, int xpos, int ypos) {
    super(target, MicropolisTool.BULLDOZER, xpos, ypos);
  }

  @Override
  public boolean demolishesLargeBuilding() {
    CityRect b = getBounds();
    for (int y = b.getY(); y < b.getY() + b.getHeight(); y++) {
      for (int x = b.getX(); x < b.getX() + b.getWidth(); x++) {
        if (getTarget().testBounds(x, y)
            && isZoneCenter(getTarget().getTile(x, y))
            && getZoneSizeFor(getTarget().getTile(x, y)).width() >= LARGE_BUILDING_WIDTH) {
          return true;
        }
      }
    }
    return false;
  }

  @Override
  void applyArea(ToolContext eff) {
    CityRect b = getBounds();

    // scan selection area for rubble, forest, etc...
    for (int y = 0; y < b.getHeight(); y++) {
      for (int x = 0; x < b.getWidth(); x++) {
        dozeIfDozeable(eff, b.getX() + x, b.getY() + y);
      }
    }

    // scan selection area for zones...
    for (int y = 0; y < b.getHeight(); y++) {
      for (int x = 0; x < b.getWidth(); x++) {
        dozeIfZoneCenter(eff, b.getX() + x, b.getY() + y);
      }
    }
  }

  private void dozeIfDozeable(ToolContext eff, int x, int y) {
    ToolContext field = new TranslatedToolEffect(eff, x, y);
    if (field.isTileDozeable()) {
      dozeField(field);
    } else if (isRadioactive(field.getTile(0, 0))
        && getTarget().hasRule(CityRule.RADIATION_CLEANUP)) {
      field.setTile(0, 0, DIRT);
      field.spend(DECONTAMINATION_COST);
    }
  }

  private void dozeIfZoneCenter(ToolContext eff, int x, int y) {
    if (isZoneCenter(eff.getTile(x, y))) {
      dozeZone(new TranslatedToolEffect(eff, x, y));
    }
  }

  private void dozeZone(ToolContext eff) {
    int currTile = eff.getTile(0, 0);

    // zone center bit is set
    assert isZoneCenter(currTile);

    CityDimension dim = getZoneSizeFor(currTile);
    assert dim.width() >= 3;
    assert dim.height() >= 3;

    eff.spend(1);

    // make explosion sound;
    // bigger zones => bigger explosions

    if (dim.width() * dim.height() < MEDIUM_BUILDING_AREA) {
      eff.makeSound(0, 0, Sound.EXPLOSION_HIGH);
    } else if (dim.width() * dim.height() < HUGE_BUILDING_AREA) {
      eff.makeSound(0, 0, Sound.EXPLOSION_LOW);
    } else {
      eff.makeSound(0, 0, Sound.EXPLOSION_BOTH);
    }

    putRubble(new TranslatedToolEffect(eff, -1, -1), dim.width(), dim.height());
  }

  private static void dozeField(ToolContext eff) {
    int tile = eff.getTile(0, 0);

    if (isOverWater(tile)) {
      // dozing over water, replace with water.
      eff.setTile(0, 0, RIVER);
    } else {
      // dozing on land, replace with land. Simple, eh?
      eff.setTile(0, 0, DIRT);
    }

    Connections.fixZone(eff);
    eff.spend(1);
  }

  private void putRubble(ToolContext eff, int w, int h) {
    for (int yy = 0; yy < h; yy++) {
      for (int xx = 0; xx < w; xx++) {
        int tile = eff.getTile(xx, yy);
        if (tile == CLEAR) {
          continue;
        }

        if (tile != RADTILE && tile != DIRT) {
          int z = isInPreview() ? 0 : getTarget().getRandom().nextInt(3);
          int nTile = TINYEXP + z;
          eff.setTile(xx, yy, nTile);
        }
      }
    }
    Connections.fixBorder(eff, w, h);
  }
}
