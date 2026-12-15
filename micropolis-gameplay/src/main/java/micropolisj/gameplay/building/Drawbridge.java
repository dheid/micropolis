// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.
package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.BRWH;
import static micropolisj.foundation.map.TileConstants.BRWV;
import static micropolisj.foundation.map.TileConstants.CHANNEL;

import java.util.random.RandomGenerator;
import micropolisj.foundation.view.SpriteKind;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.Sprite;
import micropolisj.gameplay.sprite.Sprites;

/**
 * The draw bridge of a road over water. For it to open, there must be a boat on the water, the boat
 * must be within a certain distance of the bridge, it must be where the map generator placed
 * 'channel' tiles (these are tiles that look just like regular river tiles but have a different
 * numeric value), and you must be a little lucky.
 */
final class Drawbridge {
  private static final int TILE_PIXELS = 16;

  /** A ship closer than this, in tiles, may open the bridge. */
  private static final int OPENING_DISTANCE = 300 / TILE_PIXELS;

  /** Once the ship is farther away than this, in tiles, the bridge may close again. */
  private static final int CLOSING_DISTANCE = 340 / TILE_PIXELS;

  /** One in this many steps opens a bridge for a ship nearby. */
  private static final int OPENING_CHANCE = 8;

  /** One in this many steps closes an open bridge after the ship has gone. */
  private static final int CLOSING_CHANCE = 4;

  private static final int NO_SHIP = 99_999;

  private final CityMap map;
  private final RandomGenerator random;
  private final Sprites sprites;

  Drawbridge(CityParts parts) {
    map = parts.getMap();
    random = parts.getRandom();
    sprites = parts.getSprites();
  }

  /**
   * Opens or closes the draw bridge on a road bridge tile.
   *
   * @return true if the draw bridge is open; false otherwise
   */
  boolean operate(int xpos, int ypos, int tile) {
    if (tile == BRWV || tile == BRWH) {
      closeAfterShip(xpos, ypos, tile == BRWV ? BridgeAxis.VERTICAL : BridgeAxis.HORIZONTAL);
      return true;
    }
    return openForShip(xpos, ypos, tile);
  }

  private void closeAfterShip(int xpos, int ypos, BridgeAxis axis) {
    if (random.nextInt(CLOSING_CHANCE) == 0 && distanceToShip(xpos, ypos) > CLOSING_DISTANCE) {
      toggle(xpos, ypos, axis, /* opening= */ false);
    }
  }

  /** Opens a closed bridge for a ship nearby, and tells whether it did. */
  private boolean openForShip(int xpos, int ypos, int tile) {
    if (distanceToShip(xpos, ypos) >= OPENING_DISTANCE || random.nextInt(OPENING_CHANCE) != 0) {
      return false;
    }
    BridgeAxis axis = (tile & 1) == 0 ? BridgeAxis.HORIZONTAL : BridgeAxis.VERTICAL;
    if (!isChannelBeside(xpos, ypos, axis)) {
      return false;
    }
    toggle(xpos, ypos, axis, /* opening= */ true);
    return true;
  }

  /** The map generator places channel tiles only in the very center of a river. */
  private boolean isChannelBeside(int xpos, int ypos, BridgeAxis axis) {
    return axis == BridgeAxis.HORIZONTAL
        ? ypos > 0 && map.getTile(xpos, ypos - 1) == CHANNEL
        : xpos < map.getWidth() - 1 && map.getTile(xpos + 1, ypos) == CHANNEL;
  }

  private void toggle(int xpos, int ypos, BridgeAxis axis, boolean opening) {
    // FIXME- a closed bridge with traffic on it is not
    // correctly handled by this subroutine, because the
    // the tiles representing traffic on a bridge do not match
    // the expected tile values of fromTab
    for (int i = 0; i < axis.size(); i++) {
      int x = xpos + axis.columnOffset(i);
      int y = ypos + axis.rowOffset(i);
      if (map.testBounds(x, y) && isReplaceable(map.getTile(x, y), axis.tile(i, !opening))) {
        map.setTile(x, y, axis.tile(i, opening));
      }
    }
  }

  private static boolean isReplaceable(int current, char expected) {
    return current == expected || current == CHANNEL;
  }

  /** How far away, in tiles, the nearest visible ship is. */
  private int distanceToShip(int xpos, int ypos) {
    int dist = NO_SHIP;
    for (Sprite sprite : sprites.view()) {
      if (sprite.isVisible() && sprite.getKind() == SpriteKind.SHI) {
        int x = sprite.getX() / TILE_PIXELS;
        int y = sprite.getY() / TILE_PIXELS;
        int d = Math.abs(xpos - x) + Math.abs(ypos - y);
        dist = Math.min(d, dist);
      }
    }
    return dist;
  }
}
