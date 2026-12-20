// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.generation;

import static com.google.common.base.Preconditions.checkNotNull;
import static micropolisj.foundation.map.TileConstants.DIRT;
import static micropolisj.foundation.map.TileConstants.RIVER;

import java.util.Arrays;
import java.util.Random;
import java.util.random.RandomGenerator;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.MapEvents;

/** Contains the code for generating a random map terrain. */
public final class MapGenerator {
  /** Seeds the generator until the first map replaces it with the seed of that map. */
  private static final long INITIAL_SEED = 0;

  private static final IslandCreation CREATE_ISLAND = IslandCreation.SELDOM;

  /** Out of a hundred maps, this many become islands. */
  private static final int ISLAND_CHANCE = 10;

  /** Draws the seed of a map whose seed the caller does not choose. */
  private final RandomGenerator seeds;

  private final Runnable reportWholeMapChanged;
  private final char[][] map;
  private final Random random = new Random(INITIAL_SEED);
  private final RiverStamps stamps;
  private final Rivers rivers;
  private final Woods woods;

  public MapGenerator(CityMap cityMap, RandomGenerator seeds, MapEvents events) {
    checkNotNull(cityMap);
    this.seeds = checkNotNull(seeds);
    reportWholeMapChanged = events::wholeMapChanged;
    map = cityMap.getTiles();
    stamps = new RiverStamps(cityMap);
    rivers = new Rivers(cityMap, random, stamps);
    woods = new Woods(cityMap, random);
  }

  private int getWidth() {
    return map[0].length;
  }

  private int getHeight() {
    return map.length;
  }

  /** Generate a random map terrain. */
  public void generateNewCity() {
    generateNewCity(seeds.nextLong());
  }

  /** Generates a random map terrain that is fully determined by the given seed. */
  public void generateNewCity(long seed) {
    random.setSeed(seed); // same sequence as new Random(seed)

    if (CREATE_ISLAND == IslandCreation.SELDOM && random.nextInt(100) < ISLAND_CHANCE) {
      makeIsland();
    } else {
      makeMainland();
    }
    reportWholeMapChanged.run();
  }

  /** Replaces the terrain with the sketch, with the shores and forest edges of a generated map. */
  public void drawSketch(TerrainSketch sketch) {
    random.setSeed(INITIAL_SEED); // the same sketch always looks the same
    for (int y = 0; y < map.length; y++) {
      for (int x = 0; x < map[y].length; x++) {
        map[y][x] = sketch.rawTileAt(x, y);
      }
    }
    rivers.smoothEdges();
    woods.smoothEdges();
    reportWholeMapChanged.run();
  }

  private void makeMainland() {
    if (CREATE_ISLAND == IslandCreation.ALWAYS) {
      makeNakedIsland();
    } else {
      clearMap();
    }

    int startX = 40 + random.nextInt(getWidth() - 79);
    int startY = 33 + random.nextInt(getHeight() - 66);
    rivers.carve(startX, startY);
    rivers.addLakes();
    rivers.smoothEdges();
    woods.plant();
  }

  private void makeIsland() {
    makeNakedIsland();
    rivers.smoothEdges();
    woods.plant();
  }

  private int erand() {
    int first = random.nextInt(19);
    int second = random.nextInt(19);
    return Math.min(first, second);
  }

  private void makeNakedIsland() {
    int worldX = getWidth();
    int worldY = getHeight();

    for (int y = 0; y < worldY; y++) {
      for (int x = 0; x < worldX; x++) {
        map[y][x] = RIVER;
      }
    }

    for (int y = 5; y < worldY - 5; y++) {
      for (int x = 5; x < worldX - 5; x++) {
        map[y][x] = DIRT;
      }
    }

    for (int x = 0; x < worldX - 5; x += 2) {
      stamps.big(x, erand());
      stamps.big(x, worldY - 10 - erand());
      stamps.small(x, 0);
      stamps.small(x, worldY - 6);
    }

    for (int y = 0; y < worldY - 5; y += 2) {
      stamps.big(erand(), y);
      stamps.big(worldX - 10 - erand(), y);
      stamps.small(0, y);
      stamps.small(worldX - 6, y);
    }
  }

  private void clearMap() {
    for (char[] chars : map) {
      Arrays.fill(chars, DIRT);
    }
  }
}
