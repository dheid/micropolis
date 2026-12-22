// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.sprite;

import lombok.Setter;
import micropolisj.foundation.view.SpriteKind;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.Sprite;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;

/**
 * Implements a tornado (one of the Micropolis disasters). It shakes around at random, which lets it
 * creep south-east; with {@link CityRule#TORNADO_TRACK} it instead follows a winding track in any
 * direction.
 */
public final class TornadoSprite extends Sprite implements Checkpointed {
  private static final int[] CD_X = {2, 3, 2, 0, -2, -3};
  private static final int[] CD_Y = {-2, 0, 2, 3, 2, 0};

  /** The step east and south of each heading, from none (0) and north (1) clockwise. */
  private static final int[] HEADING_X = {0, 0, 1, 1, 1, 0, -1, -1, -1};

  private static final int[] HEADING_Y = {0, -1, -1, 0, 1, 1, 1, 0, -1};

  /*
   * The track is tuned so that a tornado destroys about as much as one that only shakes: faster or
   * wider, it would cross more tiles.
   */
  /** One step in this many moves ahead along the heading, the others only sway. */
  private static final int STEPS_PER_DRIFT = 2;

  private static final int DRIFT_PIXELS = 3;
  private static final int SWAY_PIXELS = 1;

  /** One step in this many turns the heading by one eighth. */
  private static final int STEPS_PER_TURN = 100;

  private static final int FIRST_FRAME = 1;
  private static final int MIDDLE_FRAME = 2;
  private static final int LAST_FRAME = 3;
  private final CitySettings settings;
  @Setter private int count;
  private boolean fromFirstFrame;

  public TornadoSprite(CityParts parts, int xpos, int ypos) {
    super(parts, SpriteKind.TOR);
    settings = parts.getSettings();
    setX(xpos * 16 + 8);
    setY(ypos * 16 + 8);
    setWidth(48);
    setHeight(48);
    setOffx(-24);
    setOffy(-40);

    setFrame(FIRST_FRAME);
    count = 200;
  }

  @Override
  protected void moveImpl() {
    int z = nextAnimationFrame();

    if (count > 0) {
      count--;
    }

    setFrame(z);

    explodeCollidingVehicles();

    if (settings.has(CityRule.TORNADO_TRACK)) {
      followTrack();
    } else {
      shake();
    }

    if (!getMap().testBounds(toTile(getX()), toTile(getY()))) {
      // out of bounds
      setFrame(0);
      return;
    }

    if (count == 0 && getRandom().nextInt(501) == 0) {
      // early termination
      setFrame(0);
      return;
    }

    destroyTile(toTile(getX()), toTile(getY()));
  }

  private void shake() {
    int zz = getRandom().nextInt(CD_X.length);
    setX(getX() + CD_X[zz]);
    setY(getY() + CD_Y[zz]);
  }

  private void followTrack() {
    int heading = nextHeading();
    setDir(heading);
    int ahead = getRandom().nextInt(STEPS_PER_DRIFT) == 0 ? DRIFT_PIXELS : 0;
    setX(getX() + HEADING_X[heading] * ahead + sway());
    setY(getY() + HEADING_Y[heading] * ahead + sway());
  }

  /** A random heading at first, then now and then one eighth to the left or right of the last. */
  private int nextHeading() {
    int heading = getDir();
    if (heading == 0) {
      return 1 + getRandom().nextInt(HEADINGS);
    }
    if (getRandom().nextInt(STEPS_PER_TURN) != 0) {
      return heading;
    }
    int turn = getRandom().nextBoolean() ? 1 : -1;
    return Math.floorMod(heading - 1 + turn, HEADINGS) + 1;
  }

  private int sway() {
    return getRandom().nextInt(2 * SWAY_PIXELS + 1) - SWAY_PIXELS;
  }

  /** Cycles the animation through the first, middle, last and again the middle frame. */
  private int nextAnimationFrame() {
    if (getFrame() == MIDDLE_FRAME) {
      return fromFirstFrame ? LAST_FRAME : FIRST_FRAME;
    }
    fromFirstFrame = getFrame() == FIRST_FRAME;
    return MIDDLE_FRAME;
  }

  @Override
  public void sync(StateCursor state) {
    count = state.sync(count);
    fromFirstFrame = state.sync(fromFirstFrame);
  }
}
