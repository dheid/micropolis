// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.sprite;

import static micropolisj.foundation.map.TileConstants.DIRT;
import static micropolisj.foundation.map.TileConstants.FIRE;
import static micropolisj.foundation.map.TileConstants.isCombustible;
import static micropolisj.foundation.map.TileConstants.isZoneCenter;

import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.view.SpriteKind;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.Sprite;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;

/**
 * Implements an explosion. An explosion occurs when certain sprites collide, or when a zone is
 * demolished by fire.
 */
public final class ExplosionSprite extends Sprite {
  private static final int FIRST_FRAME = 1;
  private static final int LAST_FRAME = 6;

  public ExplosionSprite(CityParts parts, int x, int y) {
    super(parts, SpriteKind.EXP);
    this.setX(x);
    this.setY(y);
    setWidth(48);
    setHeight(48);
    setOffx(-24);
    setOffy(-24);
    setFrame(FIRST_FRAME);
  }

  @Override
  protected void moveImpl() {
    if (getClock().getAcycle() % 2 == 0) {
      if (getFrame() == FIRST_FRAME) {
        getEvents()
            .citySound(Sound.EXPLOSION_HIGH, new CityLocation(toTile(getX()), toTile(getY())));
        getEvents()
            .cityMessage(
                MicropolisMessage.EXPLOSION_REPORT,
                new CityLocation(toTile(getX()), toTile(getY())));
      }
      setFrame(getFrame() + 1);
    }

    if (getFrame() > LAST_FRAME) {
      setFrame(0);

      startFire(toTile(getX()), toTile(getY()));
      startFire(toTile(getX()) - 1, toTile(getY()) - 1);
      startFire(toTile(getX()) + 1, toTile(getY()) - 1);
      startFire(toTile(getX()) - 1, toTile(getY()) + 1);
      startFire(toTile(getX()) + 1, toTile(getY()) + 1);
    }
  }

  private void startFire(int xpos, int ypos) {
    if (!getMap().testBounds(xpos, ypos)) {
      return;
    }

    int t = getMap().getTile(xpos, ypos);
    if (!isCombustible(t) && t != DIRT) {
      return;
    }
    if (isZoneCenter(t)) {
      return;
    }
    getMap().setTile(xpos, ypos, (char) (FIRE + getRandom().nextInt(4)));
  }
}
