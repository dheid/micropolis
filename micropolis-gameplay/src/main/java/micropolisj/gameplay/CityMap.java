// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay;

import static com.google.common.base.Preconditions.checkArgument;
import static micropolisj.foundation.map.TileConstants.ALLBITS;
import static micropolisj.foundation.map.TileConstants.LOMASK;
import static micropolisj.foundation.map.TileConstants.PWRBIT;

import lombok.Getter;
import micropolisj.foundation.map.TileLoops;
import micropolisj.foundation.map.TileSpec;
import micropolisj.foundation.map.TileView;
import micropolisj.foundation.map.Tiles;
import micropolisj.foundation.view.MapListener;

/** The tiles of a city; tells the listeners of the map about every changed tile. */
public final class CityMap implements TileView {

  /** The size of every map; the save format depends on it. */
  static final int DEFAULT_WIDTH = 120;

  static final int DEFAULT_HEIGHT = 100;

  /** The tiles row by row, each with its flags in the upper bits. */
  @Getter private final char[][] tiles;

  private final MapEvents events;

  CityMap(int width, int height, MapEvents events) {
    tiles = new char[height][width];
    this.events = events;
  }

  @Override
  public int getWidth() {
    return tiles[0].length;
  }

  @Override
  public int getHeight() {
    return tiles.length;
  }

  @Override
  public char getTile(int xpos, int ypos) {
    return (char) (tiles[ypos][xpos] & LOMASK);
  }

  @Override
  public boolean isTilePowered(int xpos, int ypos) {
    return (tiles[ypos][xpos] & PWRBIT) == PWRBIT;
  }

  @Override
  public boolean testBounds(int xpos, int ypos) {
    return xpos >= 0 && xpos < getWidth() && ypos >= 0 && ypos < getHeight();
  }

  /** Note: this method clears the PWRBIT of the given location. */
  public void setTile(int xpos, int ypos, char newTile) {
    checkArgument((newTile & LOMASK) == newTile, "tile with flag bits: %s", (int) newTile);
    replaceTile(xpos, ypos, newTile);
  }

  /** Changes the kind of a tile but keeps its flags, such as whether it is powered. */
  void replaceTileKeepingFlags(int xpos, int ypos, int tileNumber) {
    replaceTile(xpos, ypos, (char) (tileNumber | (tiles[ypos][xpos] & ALLBITS)));
  }

  public void setTilePower(int xpos, int ypos, boolean power) {
    tiles[ypos][xpos] = (char) ((tiles[ypos][xpos] & ~PWRBIT) | (power ? PWRBIT : 0));
  }

  /**
   * Advances the tiles that turn into another one, such as an explosion. Those that loop stay as
   * they are, because their images are only shown: the listeners are told to show the next ones.
   */
  void animate() {
    boolean looping = false;
    for (int y = 0; y < tiles.length; y++) {
      for (int x = 0; x < tiles[y].length; x++) {
        if (TileLoops.isLooping(tiles[y][x] & LOMASK)) {
          looping = true;
        } else {
          advance(x, y);
        }
      }
    }
    if (looping) {
      events.report(MapListener::tilesAnimated);
    }
  }

  private void advance(int xpos, int ypos) {
    TileSpec spec = Tiles.get(tiles[ypos][xpos] & LOMASK);
    TileSpec next = spec != null ? spec.getAnimNext() : null;
    if (next != null) {
      replaceTileKeepingFlags(xpos, ypos, next.getTileNumber());
    }
  }

  private void replaceTile(int xpos, int ypos, char newTile) {
    if (tiles[ypos][xpos] != newTile) {
      tiles[ypos][xpos] = newTile;
      events.tileChanged(xpos, ypos);
    }
  }
}
