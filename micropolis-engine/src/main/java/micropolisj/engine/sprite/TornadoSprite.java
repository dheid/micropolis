// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.engine.sprite;

import lombok.Setter;
import micropolisj.engine.CityParts;
import micropolisj.engine.Sprite;
import micropolisj.engine.SpriteKind;

/** Implements a tornado (one of the Micropolis disasters). */
public final class TornadoSprite extends Sprite {
  private static final int[] CD_X = {2, 3, 2, 0, -2, -3};
  private static final int[] CD_Y = {-2, 0, 2, 3, 2, 0};
  @Setter private int count;
  private boolean flag;

  public TornadoSprite(CityParts parts, int xpos, int ypos) {
    super(parts, SpriteKind.TOR);
    setX(xpos * 16 + 8);
    setY(ypos * 16 + 8);
    setWidth(48);
    setHeight(48);
    setOffx(-24);
    setOffy(-40);

    setFrame(1);
    count = 200;
  }

  @Override
  protected void moveImpl() {
    int z = getFrame();

    if (z == 2) {
      // cycle animation

      z = flag ? 3 : 1;
    } else {
      flag = z == 1;
      z = 2;
    }

    if (count > 0) {
      count--;
    }

    setFrame(z);

    for (Sprite s : getSprites().toArray()) {
      if (checkSpriteCollision(s)
          && (s.getKind() == SpriteKind.AIR
              || s.getKind() == SpriteKind.COP
              || s.getKind() == SpriteKind.SHI
              || s.getKind() == SpriteKind.TRA)) {
        s.explodeSprite();
      }
    }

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
}
