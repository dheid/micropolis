// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.engine.tool;

import static micropolisj.engine.map.TileConstants.CLEAR;
import static micropolisj.engine.map.TileConstants.DIRT;
import static micropolisj.engine.map.TileConstants.RADTILE;
import static micropolisj.engine.map.TileConstants.RIVER;
import static micropolisj.engine.map.TileConstants.TINYEXP;
import static micropolisj.engine.map.TileConstants.getZoneSizeFor;
import static micropolisj.engine.map.TileConstants.isOverWater;
import static micropolisj.engine.map.TileConstants.isZoneCenter;

import micropolisj.engine.Micropolis;
import micropolisj.engine.event.Sound;
import micropolisj.engine.map.CityDimension;
import micropolisj.engine.map.CityRect;

class Bulldozer extends ToolStroke {
  /** Stadium, seaport, airport and power plants; zones and stations are three tiles wide. */
  private static final int LARGE_BUILDING_WIDTH = 4;

  /** Buildings covering at least this many tiles explode with a deeper sound. */
  private static final int MEDIUM_BUILDING_AREA = 16;

  /** Buildings covering at least this many tiles explode with both sounds. */
  private static final int HUGE_BUILDING_AREA = 36;

  Bulldozer(Micropolis city, int xpos, int ypos) {
    super(city, MicropolisTool.BULLDOZER, xpos, ypos);
  }

  @Override
  public boolean demolishesLargeBuilding() {
    CityRect b = getBounds();
    for (int y = b.getY(); y < b.getY() + b.getHeight(); y++) {
      for (int x = b.getX(); x < b.getX() + b.getWidth(); x++) {
        if (getCity().getCityMap().testBounds(x, y)
            && isZoneCenter(getCity().getCityMap().getTile(x, y))
            && getZoneSizeFor(getCity().getCityMap().getTile(x, y)).width()
                >= LARGE_BUILDING_WIDTH) {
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

  private static void dozeIfDozeable(ToolContext eff, int x, int y) {
    ToolContext field = new TranslatedToolEffect(eff, x, y);
    if (field.isTileDozeable()) {
      dozeField(field);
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
          int z = isInPreview() ? 0 : getCity().getRandom().nextInt(3);
          int nTile = TINYEXP + z;
          eff.setTile(xx, yy, nTile);
        }
      }
    }
    Connections.fixBorder(eff, w, h);
  }
}
