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
import micropolisj.gameplay.Sprite;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;

/** Implements a tornado (one of the Micropolis disasters). */
public final class TornadoSprite extends Sprite implements Checkpointed {
  private static final int[] CD_X = {2, 3, 2, 0, -2, -3};
  private static final int[] CD_Y = {-2, 0, 2, 3, 2, 0};
  private static final int FIRST_FRAME = 1;
  private static final int MIDDLE_FRAME = 2;
  private static final int LAST_FRAME = 3;
  @Setter private int count;
  private boolean fromFirstFrame;

  public TornadoSprite(CityParts parts, int xpos, int ypos) {
    super(parts, SpriteKind.TOR);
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

    int zz = getRandom().nextInt(CD_X.length);
    setX(getX() + CD_X[zz]);
    setY(getY() + CD_Y[zz]);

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
