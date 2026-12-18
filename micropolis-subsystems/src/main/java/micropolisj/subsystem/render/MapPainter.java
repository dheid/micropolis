// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.subsystem.render;

import static micropolisj.foundation.map.TileConstants.LIGHTNINGBOLT;
import static micropolisj.foundation.map.TileConstants.isZoneCenter;

import java.awt.Graphics;
import java.awt.Rectangle;
import micropolisj.foundation.map.TileView;
import micropolisj.foundation.view.MapSource;
import micropolisj.foundation.view.SpriteView;

/**
 * Paints a still of the map with its sprites, as the game shows it with reduced motion: zones
 * without power show their bolt instead of blinking.
 */
public final class MapPainter {

  private MapPainter() {}

  /** Paints the tiles and sprites within the clip of {@code g}, tiles as large as the images. */
  public static void paint(Graphics g, MapSource map, TileImages images) {
    paintTiles(g, map.tiles(), images);
    for (SpriteView sprite : map.sprites().get()) {
      if (sprite.isVisible()) {
        MapSprites.draw(g, sprite, images);
      }
    }
  }

  private static void paintTiles(Graphics g, TileView city, TileImages images) {
    Rectangle clip = g.getClipBounds();
    int tileWidth = images.getTileWidth();
    int tileHeight = images.getTileHeight();
    int minX = Math.max(0, clip.x / tileWidth);
    int minY = Math.max(0, clip.y / tileHeight);
    int maxX = Math.min(city.getWidth(), 1 + (clip.x + clip.width - 1) / tileWidth);
    int maxY = Math.min(city.getHeight(), 1 + (clip.y + clip.height - 1) / tileHeight);
    for (int y = minY; y < maxY; y++) {
      for (int x = minX; x < maxX; x++) {
        g.drawImage(
            images.getTileImage(shownTile(city, x, y)), x * tileWidth, y * tileHeight, null);
      }
    }
  }

  private static int shownTile(TileView city, int x, int y) {
    int cell = city.getTile(x, y);
    return isZoneCenter(cell) && !city.isTilePowered(x, y) ? LIGHTNINGBOLT : cell;
  }
}
