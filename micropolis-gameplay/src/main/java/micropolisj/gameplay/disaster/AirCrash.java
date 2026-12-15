// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.disaster;

import lombok.RequiredArgsConstructor;
import micropolisj.foundation.view.SpriteKind;
import micropolisj.gameplay.Sprite;
import micropolisj.gameplay.sprite.Sprites;

/** Crashes an airplane on the order of the player, as the original game did. */
@RequiredArgsConstructor
public final class AirCrash {
  private final Sprites sprites;

  /**
   * Crashes the first airplane in the air.
   *
   * @return true if an airplane was found and crashed.
   */
  public boolean crash() {
    Sprite airplane = sprites.find(SpriteKind.AIR);
    if (airplane == null) {
      return false;
    }
    airplane.explodeSprite();
    return true;
  }
}
