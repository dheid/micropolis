// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.sprite;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import micropolisj.foundation.view.SpriteKind;
import micropolisj.gameplay.Sprite;
import org.jspecify.annotations.Nullable;

/** The moving objects of a city, such as ships, planes and explosions. */
public final class Sprites {

  private static final Sprite[] NO_SPRITES = new Sprite[0];

  private final List<Sprite> active = new ArrayList<>();

  public void add(Sprite sprite) {
    active.add(sprite);
  }

  public @Nullable Sprite find(SpriteKind kind) {
    for (Sprite s : active) {
      if (s.getKind() == kind) {
        return s;
      }
    }
    return null;
  }

  public boolean has(SpriteKind kind) {
    return find(kind) != null;
  }

  /** Sends the police helicopter, if there is one, to a place. */
  public void sendCopterTo(int xpos, int ypos) {
    if (find(SpriteKind.COP) instanceof HelicopterSprite copter) {
      copter.setDestX(xpos);
      copter.setDestY(ypos);
    }
  }

  /** A copy, so that sprites may appear and vanish while it is used. */
  public Sprite[] toArray() {
    return active.toArray(NO_SPRITES);
  }

  public Iterable<Sprite> view() {
    return Collections.unmodifiableList(active);
  }

  /** Forgets all sprites, before those of a checkpoint are added. */
  void clear() {
    active.clear();
  }

  public void moveAll() {
    for (Sprite sprite : toArray()) {
      sprite.move();

      if (sprite.getFrame() == 0) {
        active.remove(sprite);
      }
    }
  }
}
