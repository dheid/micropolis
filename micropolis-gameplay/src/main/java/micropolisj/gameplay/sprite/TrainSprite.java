// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.sprite;

import static micropolisj.foundation.map.TileConstants.LASTRAIL;
import static micropolisj.foundation.map.TileConstants.RAILBASE;
import static micropolisj.foundation.map.TileConstants.RAILHPOWERV;
import static micropolisj.foundation.map.TileConstants.RAILVPOWERH;

import java.util.stream.IntStream;
import micropolisj.foundation.view.SpriteKind;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.Sprite;
import micropolisj.gameplay.setting.CityRule;

/**
 * Implements the commuter train. The commuter train appears if the city has a certain amount of
 * railroad track. It wanders around the city's available track randomly.
 */
public final class TrainSprite extends Sprite {
  private static final int[] C_X = {0, 16, 0, -16};
  private static final int[] C_Y = {-16, 0, 16, 0};
  private static final int[] D_X = {0, 4, 0, -4, 0};
  private static final int[] D_Y = {-4, 0, 4, 0, 0};
  private static final int[] TRAIN_PIC_2 = {1, 2, 1, 2, 5};
  private static final int TRA_GROOVE_X = 8;
  private static final int TRA_GROOVE_Y = 8;

  private static final int FRAME_NW_SE = 3;
  private static final int FRAME_SW_NE = 4;
  private static final int FRAME_UNDERWATER = 5;

  private static final int DIR_NONE = 4; // not moving

  private final CitySettings settings;

  public TrainSprite(CityParts parts, int xpos, int ypos) {
    super(parts, SpriteKind.TRA);
    settings = parts.getSettings();
    setX(xpos * 16 + TRA_GROOVE_X);
    setY(ypos * 16 + TRA_GROOVE_Y);
    setOffx(-16);
    setOffy(-16);
    setDir(DIR_NONE); // not moving
  }

  @Override
  protected void moveImpl() {
    if (getFrame() == FRAME_NW_SE || getFrame() == FRAME_SW_NE) {
      setFrame(TRAIN_PIC_2[getDir()]);
    }
    setX(getX() + D_X[getDir()]);
    setY(getY() + D_Y[getDir()]);
    if (getClock().getAcycle() % 4 == 0) {
      // should be at the center of a cell, if not, correct it
      setX(toTile(getX()) * 16 + TRA_GROOVE_X);
      setY(toTile(getY()) * 16 + TRA_GROOVE_Y);
      followTrack();
    }
  }

  /** Turns onto a neighboring track, stops at a dead end, or retires if it stood still already. */
  private void followTrack() {
    for (int d2 : directionsToTry()) {
      if (getDir() != DIR_NONE && d2 == (getDir() + 2) % 4) {
        continue;
      }

      int c = getChar(getX() + C_X[d2], getY() + C_Y[d2]);
      if (isTrack(c)) {
        turnOnto(d2, c);
        return;
      }
    }
    if (getDir() == DIR_NONE) {
      // train has nowhere to go, so retire
      setFrame(0);
      return;
    }
    setDir(DIR_NONE);
  }

  private int[] directionsToTry() {
    if (getDir() != DIR_NONE && settings.has(CityRule.STEADY_COURSES)) {
      return Courses.ofTrain(getDir(), getRandom());
    }
    int first = getRandom().nextInt(4);
    return IntStream.range(first, first + 4).map(i -> i % 4).toArray();
  }

  private static boolean isTrack(int tile) {
    return (tile >= RAILBASE && tile <= LASTRAIL) || tile == RAILVPOWERH || tile == RAILHPOWERV;
  }

  private void turnOnto(int heading, int tile) {
    if (getDir() == heading || getDir() == DIR_NONE) {
      setFrame(TRAIN_PIC_2[heading]);
    } else {
      setFrame(getDir() + heading == 3 ? FRAME_NW_SE : FRAME_SW_NE);
    }

    if (tile == RAILBASE || tile == RAILBASE + 1) {
      // underwater
      setFrame(FRAME_UNDERWATER);
    }
    setDir(heading);
  }
}
