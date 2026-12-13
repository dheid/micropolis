// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.engine;

import static micropolisj.engine.map.TileConstants.CHANNEL;

import lombok.RequiredArgsConstructor;

/** Brings new moving objects into a city. */
@RequiredArgsConstructor
final class SpriteSpawner {

  /** Directions in which a new ship leaves the map edge. */
  private static final int NORTH_EDGE = 5;

  private static final int EAST_EDGE = 7;
  private static final int SOUTH_EDGE = 1;

  private static final int MAP_EDGES = 4;

  /** Where the search for a channel starts along the top and bottom edge. */
  private static final int FIRST_COLUMN = 4;

  private static final int PIXELS_PER_TILE = 16;

  /** Smaller towns have no trains. */
  private static final int POPULATION_WITHOUT_TRAINS = 20;

  /** A train starts in one of this many occasions. */
  private static final int TRAIN_ODDS = 26;

  private final Micropolis city;
  private final Sprites sprites;

  void explode(int xpos, int ypos) {
    explodeAt(
        xpos * PIXELS_PER_TILE + PIXELS_PER_TILE / 2, ypos * PIXELS_PER_TILE + PIXELS_PER_TILE / 2);
  }

  /** Uses x,y coordinates as 1/16th-length tiles. */
  void explodeAt(int x, int y) {
    sprites.add(new ExplosionSprite(city, x, y));
  }

  /** Launches a ship where a channel reaches a randomly chosen map edge, if it does. */
  void generateShip() {
    switch (city.getRandom().nextInt(MAP_EDGES)) {
      case 0 -> launchFromRow(0, NORTH_EDGE);
      case 1 -> launchFromColumn(0, EAST_EDGE);
      case 2 -> launchFromRow(city.getHeight() - 1, SOUTH_EDGE);
      default -> launchFromColumn(city.getWidth() - 1, EAST_EDGE);
    }
  }

  private void launchFromRow(int y, int direction) {
    for (int x = FIRST_COLUMN; x < city.getWidth() - 2; x++) {
      if (city.getTile(x, y) == CHANNEL) {
        launch(x, y, direction);
        return;
      }
    }
  }

  private void launchFromColumn(int x, int direction) {
    for (int y = 1; y < city.getHeight() - 2; y++) {
      if (city.getTile(x, y) == CHANNEL) {
        launch(x, y, direction);
        return;
      }
    }
  }

  private void launch(int x, int y, int direction) {
    assert !sprites.has(SpriteKind.SHI);

    sprites.add(new ShipSprite(city, x, y, direction));
  }

  void generateCopter(int xpos, int ypos) {
    if (!sprites.has(SpriteKind.COP)) {
      sprites.add(new HelicopterSprite(city, xpos, ypos));
    }
  }

  void generatePlane(int xpos, int ypos) {
    if (!sprites.has(SpriteKind.AIR)) {
      sprites.add(new AirplaneSprite(city, xpos, ypos));
    }
  }

  void generateTrain(int xpos, int ypos) {
    if (city.getTotalPop() > POPULATION_WITHOUT_TRAINS
        && !sprites.has(SpriteKind.TRA)
        && city.getRandom().nextInt(TRAIN_ODDS) == 0) {
      sprites.add(new TrainSprite(city, xpos, ypos));
    }
  }
}
