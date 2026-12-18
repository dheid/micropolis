// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.subsystem.render;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Point;
import micropolisj.foundation.view.SpriteView;

/** Where the sprites of the city are on a map with tiles of a given size, and how they look. */
final class MapSprites {
  private static final int SPRITE_UNITS_PER_TILE = 16;

  private MapSprites() {}

  static void draw(Graphics g, SpriteView sprite, TileImages images) {
    assert sprite.isVisible();

    Point p =
        new Point(
            (sprite.getX() + sprite.getOffx()) * images.getTileWidth() / SPRITE_UNITS_PER_TILE,
            (sprite.getY() + sprite.getOffy()) * images.getTileHeight() / SPRITE_UNITS_PER_TILE);

    Image img = images.getSpriteImage(sprite.getKind(), sprite.getFrame() - 1);
    if (img != null) {
      g.drawImage(img, p.x, p.y, null);
    } else {
      g.setColor(Color.RED);
      g.fillRect(p.x, p.y, 16, 16);
      g.setColor(Color.WHITE);
      g.drawString(Integer.toString(sprite.getFrame() - 1), p.x, p.y);
    }
  }
}
