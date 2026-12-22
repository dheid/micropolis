// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay;

import static com.google.common.base.Preconditions.checkArgument;
import static micropolisj.foundation.map.TileConstants.NUMBER_MASK;
import static micropolisj.foundation.map.TileConstants.PWRBIT;
import static micropolisj.foundation.map.TileConstants.TRAIN_STATION;

import java.util.Arrays;
import lombok.Getter;
import micropolisj.foundation.map.TileLoops;
import micropolisj.foundation.map.TileView;
import micropolisj.foundation.map.TripTiles;
import micropolisj.foundation.view.MapListener;
import micropolisj.gameplay.power.PowerTiles;

/** The tiles of a city; tells the listeners of the map about every changed tile. */
public final class CityMap implements TileView {

  /** The size of every map; the save format depends on it. */
  public static final int DEFAULT_WIDTH = 120;

  public static final int DEFAULT_HEIGHT = 100;

  /**
   * The tiles row by row, each with its flags in the upper bits. Whoever writes to them directly
   * calls {@link MapEvents#wholeMapChanged} afterwards.
   */
  @Getter private final char[][] tiles;

  private final MapEvents events;

  /**
   * The rows that {@link #animate} need not read, because no tile of them changed since it last
   * read them. Most rows stand still in most frames, and reading all of them took half the CPU time
   * of a simulation at full speed.
   */
  private final boolean[] knownRows;

  /** Whether each of the known rows holds a tile that loops. */
  private final boolean[] loopingRows;

  /** The changes of the whole map that the known rows include. */
  private int knownMapChanges;

  /** The changes of single tiles that were a gain for trips. */
  private int tripGains;

  /** The changes of single tiles that made a road or removed one. */
  private int roadChanges;

  /** The changes of single tiles that the distribution of the power can see. */
  private int powerChanges;

  CityMap(int width, int height, MapEvents events) {
    tiles = new char[height][width];
    this.events = events;
    knownRows = new boolean[height];
    loopingRows = new boolean[height];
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
    return (char) (tiles[ypos][xpos] & NUMBER_MASK);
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
    checkArgument((newTile & NUMBER_MASK) == newTile, "tile with flag bits: %s", (int) newTile);
    replaceTile(xpos, ypos, newTile);
  }

  /** Changes the kind of a tile but keeps its flags, such as whether it is powered. */
  void replaceTileKeepingFlags(int xpos, int ypos, int tileNumber) {
    replaceTile(xpos, ypos, (char) (tileNumber | (tiles[ypos][xpos] & PWRBIT)));
  }

  public void setTilePower(int xpos, int ypos, boolean power) {
    // trips may change between road and rail at a station only while it has power
    if (power && !isTilePowered(xpos, ypos) && getTile(xpos, ypos) == TRAIN_STATION) {
      tripGains++;
    }
    tiles[ypos][xpos] = (char) ((tiles[ypos][xpos] & ~PWRBIT) | (power ? PWRBIT : 0));
  }

  /**
   * Advances the tiles that turn into another one, such as an explosion. Those that loop stay as
   * they are, because their images are only shown: the listeners are told to show the next ones.
   */
  void animate() {
    if (knownMapChanges != events.getWholeMapChanges()) {
      knownMapChanges = events.getWholeMapChanges();
      Arrays.fill(knownRows, false);
    }
    boolean looping = false;
    for (int y = 0; y < tiles.length; y++) {
      if (!knownRows[y]) {
        animateRow(y);
      }
      looping |= loopingRows[y];
    }
    if (looping) {
      events.report(MapListener::tilesAnimated);
    }
  }

  private void animateRow(int ypos) {
    // first, because a tile that is replaced below makes the row unknown again for the next frame
    knownRows[ypos] = true;
    boolean looping = false;
    char[] row = tiles[ypos];
    for (int x = 0; x < row.length; x++) {
      int tile = row[x] & NUMBER_MASK;
      int successor = TileLoops.successorOf(tile);
      if (successor == tile) {
        looping |= TileLoops.isLooping(tile);
      } else {
        replaceTileKeepingFlags(x, ypos, successor);
      }
    }
    loopingRows[ypos] = looping;
  }

  /** Counts the changes that can make a trip cheaper or add a destination, whole maps too. */
  public int getTripReliefs() {
    return tripGains + events.getWholeMapChanges();
  }

  /** Counts the changes that make a road or remove one, whole maps too. */
  public int getRoadChanges() {
    return roadChanges + events.getWholeMapChanges();
  }

  /**
   * Counts the changes that make or remove a conductor or a power plant, whole maps too; the power
   * flag of a tile is none.
   */
  public int getPowerChanges() {
    return powerChanges + events.getWholeMapChanges();
  }

  private void replaceTile(int xpos, int ypos, char newTile) {
    if (tiles[ypos][xpos] != newTile) {
      if (TripTiles.isGain(tiles[ypos][xpos], newTile)) {
        tripGains++;
      }
      if (TripTiles.isRoadChange(tiles[ypos][xpos], newTile)) {
        roadChanges++;
      }
      if (PowerTiles.differ(tiles[ypos][xpos], newTile)) {
        powerChanges++;
      }
      tiles[ypos][xpos] = newTile;
      knownRows[ypos] = false;
      events.tileChanged(xpos, ypos);
    }
  }
}
