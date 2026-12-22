// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.sprite;

import micropolisj.foundation.view.SpriteKind;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.Sprite;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;

/**
 * Implements the airplane. The airplane appears if the city contains an airport. It first takes
 * off, then flies around randomly, occassionally crashing.
 */
public final class AirplaneSprite extends Sprite implements Checkpointed {
  private final CitySettings settings;
  // Note: frames 1-8 used for regular movement
  //    9-11 used for Taking off
  private static final int[] CD_X = {0, 0, 6, 8, 6, 0, -6, -8, -6, 8, 8, 8};
  private static final int[] CD_Y = {0, -8, -6, 0, 6, 8, 6, 0, -6, 0, 0, 0};
  private static final int FIRST_TAKE_OFF_FRAME = 9;
  private static final int CLIMBING_FRAME = 3;
  private static final int ARRIVAL_DISTANCE = 50;
  private int destX;
  private int destY;

  public AirplaneSprite(CityParts parts, int xpos, int ypos) {
    super(parts, SpriteKind.AIR);
    settings = parts.getSettings();
    setX(xpos * 16 + 8);
    setY(ypos * 16 + 8);
    setWidth(48);
    setHeight(48);
    setOffx(-24);
    setOffy(-24);

    destY = getY();
    if (xpos > getMap().getWidth() - 20) {
      // not enough room to east of airport for taking off
      destX = getX() - 200;
      setFrame(7);
    } else {
      destX = getX() + 200;
      setFrame(11);
    }
  }

  @Override
  protected void moveImpl() {
    int z = steer();

    if (getDis(getX(), getY(), destX, destY) < ARRIVAL_DISTANCE) { // at destination
      // FIXME- original code allows destination to be off-the-map
      destX = getRandom().nextInt(getMap().getWidth()) * 16 + 8;
      destY = getRandom().nextInt(getMap().getHeight()) * 16 + 8;
    }

    if (!settings.getOptions().noDisasters() && !settings.has(CityRule.CAREFUL_PILOTS)) {
      crashIntoAircraft();
    }

    setX(getX() + CD_X[z]);
    setY(getY() + CD_Y[z]);
  }

  /** Takes off or turns towards the destination and returns the frame to fly with. */
  private int steer() {
    int z = getFrame();

    if (getClock().getAcycle() % 5 != 0) {
      return z;
    }
    if (z >= FIRST_TAKE_OFF_FRAME) { // plane is still taking off
      z--;
      if (z < FIRST_TAKE_OFF_FRAME) {
        z = CLIMBING_FRAME;
      }
    } else if (!keepsHeading(z)) { // go to destination
      z = turnTo(z, getDir(getX(), getY(), destX, destY));
    }
    setFrame(z);
    return z;
  }

  private boolean keepsHeading(int heading) {
    return settings.has(CityRule.STEADY_COURSES)
        && Courses.isGoodFor(CD_X[heading], CD_Y[heading], destX - getX(), destY - getY());
  }

  private void crashIntoAircraft() {
    boolean explode = false;

    for (Sprite s : getSprites().toArray()) {
      if (!equals(s)
          && (s.getKind() == SpriteKind.AIR || s.getKind() == SpriteKind.COP)
          && checkSpriteCollision(s)) {
        s.explodeSprite();
        explode = true;
      }
    }
    if (explode) {
      explodeSprite();
    }
  }

  @Override
  public void sync(StateCursor state) {
    destX = state.sync(destX);
    destY = state.sync(destY);
  }
}
