// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.engine.tool;

import static micropolisj.engine.map.TileConstants.CLEAR;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import lombok.Getter;
import micropolisj.engine.event.Sound;
import micropolisj.engine.map.CityLocation;
import micropolisj.engine.map.CityRect;

/** Effects of a tool collected before they are applied to the city. */
public class ToolPreview implements ToolContext {
  private static final short[][] NO_TILES = new short[0][0];

  @Getter private final List<SoundInfo> sounds;

  @Getter private int offsetX;

  @Getter private int offsetY;

  @Getter private short[][] tiles;

  @Getter private int cost;

  @Getter private ToolResult toolResult;

  ToolPreview() {
    tiles = NO_TILES;
    sounds = new ArrayList<>();
    toolResult = ToolResult.NONE;
  }

  @Override
  public int getTile(int dx, int dy) {
    return inRange(dx, dy) ? tiles[offsetY + dy][offsetX + dx] : CLEAR;
  }

  public CityRect getBounds() {
    return new CityRect(-offsetX, -offsetY, getWidth(), getHeight());
  }

  int getWidth() {
    return tiles.length == 0 ? 0 : tiles[0].length;
  }

  int getHeight() {
    return tiles.length;
  }

  private boolean inRange(int dx, int dy) {
    return offsetY + dy >= 0
        && offsetY + dy < getHeight()
        && offsetX + dx >= 0
        && offsetX + dx < getWidth();
  }

  private void expandTo(int dx, int dy) {
    if (tiles == null || tiles.length == 0) {
      tiles = new short[1][1];
      tiles[0][0] = CLEAR;
      offsetX = -dx;
      offsetY = -dy;
      return;
    }

    // expand each existing row as needed
    for (int i = 0; i < tiles.length; i++) {
      short[] a = tiles[i];
      if (offsetX + dx >= a.length) {
        int newLen = offsetX + dx + 1;
        short[] aa = Arrays.copyOf(a, newLen);
        Arrays.fill(aa, a.length, newLen, CLEAR);
        tiles[i] = aa;
      } else if (offsetX + dx < 0) {
        int addl = -(offsetX + dx);
        int newLen = a.length + addl;
        short[] aa = new short[newLen];
        System.arraycopy(a, 0, aa, addl, a.length);
        Arrays.fill(aa, 0, addl, CLEAR);
        tiles[i] = aa;
      }
    }

    if (offsetX + dx < 0) {
      int addl = -(offsetX + dx);
      offsetX += addl;
    }

    int width = tiles[0].length;
    if (offsetY + dy >= tiles.length) {
      int newLen = offsetY + dy + 1;
      short[][] newTiles = Arrays.copyOf(tiles, newLen);
      for (int i = tiles.length; i < newLen; i++) {
        newTiles[i] = new short[width];
        Arrays.fill(newTiles[i], CLEAR);
      }
      tiles = newTiles;
    } else if (offsetY + dy < 0) {
      int addl = -(offsetY + dy);
      int newLen = tiles.length + addl;
      short[][] newTiles = new short[newLen][width];
      System.arraycopy(tiles, 0, newTiles, addl, tiles.length);
      for (int i = 0; i < addl; i++) {
        Arrays.fill(newTiles[i], CLEAR);
      }
      tiles = newTiles;

      offsetY += addl;
    }
  }

  @Override
  public void makeSound(int dx, int dy, Sound sound) {
    sounds.add(new SoundInfo(new CityLocation(dx, dy), sound));
  }

  @Override
  public void setTile(int dx, int dy, int tileValue) {
    expandTo(dx, dy);
    tiles[offsetY + dy][offsetX + dx] = (short) tileValue;
  }

  @Override
  public void spend(int amount) {
    cost += amount;
  }

  @Override
  public void toolResult(ToolResult tr) {
    toolResult = tr;
  }
}
