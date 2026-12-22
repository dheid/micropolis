// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.sprite;

import static micropolisj.foundation.map.TileConstants.BRWH;
import static micropolisj.foundation.map.TileConstants.BRWV;
import static micropolisj.foundation.map.TileConstants.CHANNEL;
import static micropolisj.foundation.map.TileConstants.POWERBASE;
import static micropolisj.foundation.map.TileConstants.RAILBASE;
import static micropolisj.foundation.map.TileConstants.RIVER;

import java.util.stream.IntStream;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.view.SpriteKind;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.Sprite;
import micropolisj.gameplay.event.Sound;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;

/**
 * Implements the cargo ship. The cargo ship is created if the city contains a sea port. It follows
 * the river "channel" that was originally generated. It frequently turns around.
 */
public final class ShipSprite extends Sprite implements Checkpointed {
  private final CitySettings settings;
  private static final int[] BD_X = {0, 0, 1, 1, 1, 0, -1, -1, -1};
  private static final int[] BD_Y = {0, -1, -1, 0, 1, 1, 1, 0, -1};
  private static final int[] BP_X = {0, 0, 2, 2, 2, 0, -2, -2, -2};
  private static final int[] BP_Y = {0, -2, -2, 0, 2, 2, 2, 0, -2};
  private static final int[] BOAT_CLEAR_TABLE = {
    RIVER, CHANNEL, POWERBASE, POWERBASE + 1, RAILBASE, RAILBASE + 1, BRWH, BRWV
  };
  private static final int NO_COURSE = 10;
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
    setDir(NO_COURSE);
    count = 1;
  }

  private static boolean tryOther(int tile, int oldDir, int newDir) {
    if (newDir != opposite(oldDir)) {
      return false;
    }

    return tile == POWERBASE || tile == POWERBASE + 1 || tile == RAILBASE || tile == RAILBASE + 1;
  }

  private static int opposite(int heading) {
    int turned = heading + HALF_TURN;
    return turned > HEADINGS ? turned - HEADINGS : turned;
  }

  @Override
  protected void moveImpl() {
    int t = RIVER;

    honk();

    count--;
    if (count <= 0) {
      count = 9;
      if (newDir != getFrame()) {
        setFrame(turnTo(getFrame(), newDir));
        return;
      }
      t = chooseCourse();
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

    if (!isNavigable(t) && !settings.getOptions().noDisasters()) {
      explodeSprite();
      destroyTile(toTile(getX()), toTile(getY()));
    }
  }

  private void honk() {
    soundCount--;
    if (soundCount <= 0) {
      if (getRandom().nextInt(4) == 0) {
        getEvents().citySound(Sound.HONKHONK_LOW, new CityLocation(toTile(getX()), toTile(getY())));
      }
      soundCount = 200;
    }
  }

  /**
   * Looks for water ahead, beginning with a random heading or, on a steady course, straight on.
   *
   * @return the last tile that was looked at
   */
  private int chooseCourse() {
    int t = RIVER;
    for (int z : headingsToTry()) {
      int xpos = toTile(getX()) + BD_X[z];
      int ypos = toTile(getY()) + BD_Y[z];
      if (z == getDir() || !getMap().testBounds(xpos, ypos)) {
        continue;
      }

      t = getMap().getTile(xpos, ypos);
      if (t == CHANNEL || t == BRWH || t == BRWV || tryOther(t, getDir(), z)) {
        newDir = z;
        setFrame(turnTo(getFrame(), newDir));
        setDir(opposite(z));
        return t;
      }
    }

    if (settings.has(CityRule.CAREFUL_PILOTS)) {
      turnBack();
      return RIVER;
    }

    setDir(NO_COURSE);
    newDir = getRandom().nextInt(HEADINGS) + 1;
    return t;
  }

  private int[] headingsToTry() {
    if (settings.has(CityRule.STEADY_COURSES)) {
      return Courses.bySmallestTurn(getFrame(), getRandom());
    }
    int first = getRandom().nextInt(HEADINGS);
    return IntStream.range(first, first + HEADINGS).map(i -> i % HEADINGS + 1).toArray();
  }

  /** Heads back where the ship came from; a ship without that way either leaves the map. */
  private void turnBack() {
    if (getDir() == NO_COURSE) {
      setFrame(0);
      return;
    }
    newDir = getDir();
    setFrame(turnTo(getFrame(), newDir));
    setDir(opposite(newDir));
  }

  private static boolean isNavigable(int tile) {
    for (int clear : BOAT_CLEAR_TABLE) {
      if (tile == clear) {
        return true;
      }
    }
    return false;
  }

  private boolean spriteInBounds() {
    int xpos = toTile(getX());
    int ypos = toTile(getY());
    return getMap().testBounds(xpos, ypos);
  }

  @Override
  public void sync(StateCursor state) {
    newDir = state.sync(newDir);
    count = state.sync(count);
    soundCount = state.sync(soundCount);
  }
}
