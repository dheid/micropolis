// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.engine.sprite;

import static micropolisj.engine.map.TileConstants.BRWH;
import static micropolisj.engine.map.TileConstants.BRWV;
import static micropolisj.engine.map.TileConstants.CHANNEL;
import static micropolisj.engine.map.TileConstants.POWERBASE;
import static micropolisj.engine.map.TileConstants.RAILBASE;
import static micropolisj.engine.map.TileConstants.RIVER;

import micropolisj.engine.CityParts;
import micropolisj.engine.CitySettings;
import micropolisj.engine.Sprite;
import micropolisj.engine.SpriteKind;
import micropolisj.engine.event.Sound;
import micropolisj.engine.map.CityLocation;

/**
 * Implements the cargo ship. The cargo ship is created if the city contains a sea port. It follows
 * the river "channel" that was originally generated. It frequently turns around.
 */
public final class ShipSprite extends Sprite {
  private final CitySettings settings;
  private static final int[] BD_X = {0, 0, 1, 1, 1, 0, -1, -1, -1};
  private static final int[] BD_Y = {0, -1, -1, 0, 1, 1, 1, 0, -1};
  private static final int[] BP_X = {0, 0, 2, 2, 2, 0, -2, -2, -2};
  private static final int[] BP_Y = {0, -2, -2, 0, 2, 2, 2, 0, -2};
  private static final int[] BOAT_CLEAR_TABLE = {
    RIVER, CHANNEL, POWERBASE, POWERBASE + 1, RAILBASE, RAILBASE + 1, BRWH, BRWV
  };
  private int newDir;
  private int count;
  private int soundCount;

  public ShipSprite(CityParts parts, int xpos, int ypos, int edge) {
    super(parts, SpriteKind.SHI);
    settings = parts.getSettings();
    setX(xpos * 16 + 8);
    setY(ypos * 16 + 8);
    setWidth(48);
    setHeight(48);
    setOffx(-24);
    setOffy(-24);
    setFrame(edge);
    newDir = edge;
    setDir(10);
    count = 1;
  }

  private static boolean tryOther(int tile, int oldDir, int newDir) {
    int z = oldDir + 4;
    if (z > 8) {
      z -= 8;
    }
    if (newDir != z) {
      return false;
    }

    return tile == POWERBASE || tile == POWERBASE + 1 || tile == RAILBASE || tile == RAILBASE + 1;
  }

  @Override
  protected void moveImpl() {
    int t = RIVER;

    soundCount--;
    if (soundCount <= 0) {
      if (getRandom().nextInt(4) == 0) {
        getEvents().citySound(Sound.HONKHONK_LOW, new CityLocation(toTile(getX()), toTile(getY())));
      }
      soundCount = 200;
    }

    count--;
    if (count <= 0) {
      count = 9;
      if (newDir != getFrame()) {
        setFrame(turnTo(getFrame(), newDir));
        return;
      }
      int tem = getRandom().nextInt(8);
      int pem;
      for (pem = tem; pem < tem + 8; pem++) {
        int z = pem % 8 + 1;
        if (z == getDir()) {
          continue;
        }

        int xpos = toTile(getX()) + BD_X[z];
        int ypos = toTile(getY()) + BD_Y[z];

        if (getMap().testBounds(xpos, ypos)) {
          t = getMap().getTile(xpos, ypos);
          if (t == CHANNEL || t == BRWH || t == BRWV || tryOther(t, getDir(), z)) {
            newDir = z;
            setFrame(turnTo(getFrame(), newDir));
            setDir(z + 4);
            if (getDir() > 8) {
              setDir(getDir() - 8);
            }
            break;
          }
        }
      }

      if (pem == tem + 8) {
        setDir(10);
        newDir = getRandom().nextInt(8) + 1;
      }
    } else {
      int z = getFrame();
      if (z == newDir) {
        setX(getX() + BP_X[z]);
        setY(getY() + BP_Y[z]);
      }
    }

    if (!spriteInBounds()) {
      setFrame(0);
      return;
    }

    boolean found = false;
    for (int z : BOAT_CLEAR_TABLE) {
      if (t == z) {
        found = true;
        break;
      }
    }
    if (!found) {
      if (!settings.getOptions().noDisasters()) {
        explodeSprite();
        destroyTile(toTile(getX()), toTile(getY()));
      }
    }
  }

  private boolean spriteInBounds() {
    int xpos = toTile(getX());
    int ypos = toTile(getY());
    return getMap().testBounds(xpos, ypos);
  }
}
