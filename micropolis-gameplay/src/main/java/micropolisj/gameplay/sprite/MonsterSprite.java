// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.sprite;

import static com.google.common.base.Preconditions.checkState;

import lombok.Getter;
import lombok.Setter;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.view.SpriteKind;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.Sprite;
import micropolisj.gameplay.event.Sound;
import micropolisj.gameplay.overlay.OverlayScans;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;

/** Implements a monster (one of the Micropolis disasters). */
public final class MonsterSprite extends Sprite implements Checkpointed {
  private final OverlayScans scans;
  private final CitySettings settings;
  private final MonsterTurns turns;
  // movement deltas
  private static final int[] G_X = {2, 2, -2, -2, 0};
  private static final int[] G_Y = {-2, 2, 2, -2, 0};
  // The original counts from the upper left corner of its picture, drawn 24 pixels further east;
  // this sprite counts from the middle of the picture. These offsets translate between the two.
  private static final int START_X = 96;
  private static final int START_Y = 24;
  private static final int HOT_SPOT_OFFSET = -8; // the spot that leaves the map
  private static final int FEET_Y_OFFSET = -8; // the spot that is trampled
  private static final int STEPS_PER_HEADING = 3;
  private static final int LAST_STEP = STEPS_PER_HEADING - 1;
  private static final int BASIC_HEADINGS = 4;
  private static final int TRANSITION_HEADING = BASIC_HEADINGS; // turning between two headings
  private static final int HIDDEN_FRAME = 0;
  private static final int ARRIVAL_DISTANCE = 60;
  private int origX;
  private int origY;

  // GODZILLA FRAMES
  //   1...3 : northeast
  //   4...6 : southeast
  //   7...9 : southwest
  //  10..12 : northwest
  //      13 : north
  //      14 : east
  //      15 : south
  //      16 : west
  @Setter private int count;
  @Setter private int soundCount;
  @Getter @Setter private int destX;
  @Getter @Setter private int destY;
  @Setter private boolean flag; // true if the monster wants to return home
  private int step;

  /**
   * Creates a monster for the spot at the given tile. As in the original game it appears some tiles
   * east of it.
   */
  public MonsterSprite(CityParts parts, int xpos, int ypos) {
    super(parts, SpriteKind.GOD);
    scans = parts.getScans();
    settings = parts.getSettings();
    turns = new MonsterTurns(parts.getRandom());
    setX(xpos * 16 + START_X);
    setY(ypos * 16 + START_Y);
    setWidth(48);
    setHeight(48);
    setOffx(-24);
    setOffy(-24);

    origX = getX();
    origY = getY();

    setFrame(
        xpos > getMap().getWidth() / 2
            ? ypos > getMap().getHeight() / 2 ? 10 : 7
            : ypos > getMap().getHeight() / 2 ? 1 : 4);

    count = 1000;
    CityLocation p = scans.getLocationOfMaxPollution();
    destX = p.getX() * 16 + 8;
    destY = p.getY() * 16 + 8;
    flag = false;
    step = 1;
  }

  @Override
  protected void moveImpl() {
    if (getFrame() == HIDDEN_FRAME) {
      return;
    }

    if (soundCount > 0) {
      soundCount--;
    }

    int d = (getFrame() - 1) / STEPS_PER_HEADING; // basic direction
    int next = d < BASIC_HEADINGS ? walk(d) : turn();
    setFrame(next);
    if (next == HIDDEN_FRAME) {
      return;
    }

    assert getFrame() >= 1 && getFrame() <= 16;

    int heading = Math.min((next - 1) / STEPS_PER_HEADING, TRANSITION_HEADING);
    setX(getX() + G_X[heading]);
    setY(getY() + G_Y[heading]);

    if (count > 0) {
      count--;
    }

    int c = getChar(getX() + HOT_SPOT_OFFSET, getY() + HOT_SPOT_OFFSET);
    // Deliberately no death on water: the original also removes the monster over a plain river
    // tile,
    // which makes most monsters vanish with their first step (#379).
    if (c == -1) {
      setFrame(HIDDEN_FRAME); // kill zilla
    }

    explodeCollidingVehicles();
    destroyTile(toTile(getX()), toTile(getY() + FEET_Y_OFFSET));
  }

  /**
   * Walks north, east, south or west, and returns the next frame: hidden once the monster is back
   * home.
   */
  private int walk(int d) {
    int z = nextStep((getFrame() - 1) % STEPS_PER_HEADING);

    if (getDis(getX(), getY(), destX, destY) < ARRIVAL_DISTANCE) {

      // reached destination

      if (flag) {
        // destination was origX, origY;
        // hide the sprite
        return HIDDEN_FRAME;
      }
      // destination was the pollution center
      chooseNextDestination();
    }

    int c = wantedHeading();

    if (c != d && getRandom().nextInt(11) == 0) {
      z = turns.sideOf(d, c, isPurposeful());
      roar();
      return frameOf(TRANSITION_HEADING, z);
    }
    return frameOf(d, z);
  }

  /**
   * Heads for home. A purposeful monster wanders less, so while its count runs it first tramples on
   * to other places of the city; otherwise it would destroy only half as much as the original one.
   */
  private void chooseNextDestination() {
    if (count > 0 && isPurposeful()) {
      destX = getRandom().nextInt(getMap().getWidth()) * 16 + 8;
      destY = getRandom().nextInt(getMap().getHeight()) * 16 + 8;
      return;
    }
    flag = true;
    destX = origX;
    destY = origY;
  }

  private boolean isPurposeful() {
    return settings.has(CityRule.PURPOSEFUL_MONSTER);
  }

  /** The one of the four basic headings that leads to the destination. */
  private int wantedHeading() {
    int heading = (getDir(getX(), getY(), destX, destY) - 1) / 2;
    assert heading >= 0 && heading < BASIC_HEADINGS;
    return heading;
  }

  /** Swings the step index back and forth through the frames of a heading. */
  private int nextStep(int z) {
    assert step == -1 || step == 1;
    if (z == LAST_STEP) {
      step = -1;
    }
    if (z == 0) {
      step = 1;
    }
    return z + step;
  }

  private void roar() {
    if (soundCount == 0) {
      getEvents().citySound(Sound.MONSTER, new CityLocation(toTile(getX()), toTile(getY())));
      soundCount = 50 + getRandom().nextInt(101);
    }
  }

  /** Completes a turn or keeps turning, and returns the next frame. */
  private int turn() {
    assert getFrame() >= 13 && getFrame() <= 16;

    boolean purposeful = isPurposeful();
    if (getRandom().nextInt(4) == 0) {
      return turns.endOf((getFrame() - 13) % 4, wantedHeading(), purposeful);
    }
    // The original turns the last turning frame into the first one, so that a turn there rarely
    // ends facing west; a purposeful monster keeps its turning frame.
    return purposeful
        ? getFrame()
        : frameOf(TRANSITION_HEADING, (getFrame() - 1) % STEPS_PER_HEADING);
  }

  private static int frameOf(int heading, int stepIndex) {
    return heading * STEPS_PER_HEADING + stepIndex + 1;
  }

  @Override
  public void sync(StateCursor state) {
    origX = state.sync(origX);
    origY = state.sync(origY);
    count = state.sync(count);
    soundCount = state.sync(soundCount);
    destX = state.sync(destX);
    destY = state.sync(destY);
    flag = state.sync(flag);
    step = state.sync(step);
    checkState(step == 1 || step == -1, "no step %s", step);
  }
}
