// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.engine;

import static micropolisj.engine.map.TileConstants.*;

import java.util.ArrayList;
import java.util.List;
import java.util.random.RandomGenerator;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.engine.event.MicropolisMessage;
import micropolisj.engine.event.Sound;
import micropolisj.engine.map.CityLocation;

/** Disasters that strike by chance or on the order of the player. */
final class Disasters {
  private final Micropolis city;
  private final RandomGenerator random;
  private final RoamingDisasters roaming;

  /** The number of turns the flood will last. */
  @Getter(AccessLevel.PACKAGE)
  private int floodCnt;

  Disasters(Micropolis city) {
    this.city = city;
    this.random = city.getRandom();
    this.roaming = new RoamingDisasters(city);
  }

  /** Lets a flood come to an end over time. */
  void recede() {
    if (floodCnt > 0) {
      floodCnt--;
    }
  }

  void meltdownAt(int xpos, int ypos) {

    city.makeExplosion(xpos - 1, ypos - 1);
    city.makeExplosion(xpos - 1, ypos + 2);
    city.makeExplosion(xpos + 2, ypos - 1);
    city.makeExplosion(xpos + 2, ypos + 2);

    for (int x = xpos - 1; x < xpos + 3; x++) {
      for (int y = ypos - 1; y < ypos + 3; y++) {
        city.setTile(x, y, (char) (FIRE + random.nextInt(4)));
      }
    }

    for (int z = 0; z < 200; z++) {
      int x = xpos - 20 + random.nextInt(41);
      int y = ypos - 15 + random.nextInt(31);
      // powered tiles are spared, as they always were in this game
      if (!city.testBounds(x, y) || city.isTilePowered(x, y)) {
        continue;
      }

      int t = city.getTile(x, y);
      if (isZoneCenter(t)) {
        continue;
      }
      if (isCombustible(t) || t == DIRT) {
        city.setTile(x, y, RADTILE);
      }
    }

    city.sendMessageAt(MicropolisMessage.MELTDOWN_REPORT, xpos, ypos);
  }

  void earthquake() {
    city.makeSound(city.getCenterMassX(), city.getCenterMassY(), Sound.EXPLOSION_LOW);
    city.fireEarthquakeStarted();

    city.sendMessageAt(
        MicropolisMessage.EARTHQUAKE_REPORT, city.getCenterMassX(), city.getCenterMassY());
    int time = random.nextInt(701) + 300;
    for (int z = 0; z < time; z++) {
      int x = random.nextInt(city.getWidth());
      int y = random.nextInt(city.getHeight());
      assert city.testBounds(x, y);

      if (isVulnerable(city.getTile(x, y))) {
        if (random.nextInt(4) == 0) {
          city.setTile(x, y, (char) (FIRE + random.nextInt(8)));
        } else {
          city.setTile(x, y, (char) (RUBBLE + random.nextInt(4)));
        }
      }
    }
  }

  void fire() {
    // forty attempts at finding place to start fire
    for (int t = 0; t < 40; t++) {
      int x = random.nextInt(city.getWidth());
      int y = random.nextInt(city.getHeight());
      int tile = city.getTile(x, y);
      if (!isZoneCenter(tile) && isCombustible(tile) && tile > 21 && tile < LASTZONE) {
        city.setTile(x, y, (char) (FIRE + random.nextInt(8)));
        city.sendMessageAt(MicropolisMessage.FIRE_REPORT, x, y);
        return;
      }
    }
  }

  /**
   * Force a meltdown to occur.
   *
   * @return true if a metldown was initiated.
   */
  boolean meltdown() {
    List<CityLocation> candidates = new ArrayList<>();
    for (int y = 0; y < city.getHeight(); y++) {
      for (int x = 0; x < city.getWidth(); x++) {
        if (city.getTile(x, y) == NUCLEAR) {
          candidates.add(new CityLocation(x, y));
        }
      }
    }

    if (candidates.isEmpty()) {
      // tell caller that no nuclear plants were found
      return false;
    }

    int i = random.nextInt(candidates.size());
    CityLocation p = candidates.get(i);
    meltdownAt(p.getX(), p.getY());
    return true;
  }

  void monster() {
    roaming.monster();
  }

  void tornado() {
    roaming.tornado();
  }

  void flood() {
    for (int z = 0; z < 300; z++) {
      int x = random.nextInt(city.getWidth());
      int y = random.nextInt(city.getHeight());
      if (isRiverEdge(city.getTile(x, y)) && floodNeighborOf(x, y)) {
        return;
      }
    }
  }

  /** Lets the water spill over to the first floodable neighbor, north, east, south or west. */
  private boolean floodNeighborOf(int x, int y) {
    int[] dx = {0, 1, 0, -1};
    int[] dy = {-1, 0, 1, 0};
    for (int t = 0; t < dx.length; t++) {
      int xx = x + dx[t];
      int yy = y + dy[t];
      if (city.testBounds(xx, yy)
          && !city.isTilePowered(xx, yy)
          && isFloodable(city.getTile(xx, yy))) {
        city.setTile(xx, yy, FLOOD);
        floodCnt = 30;
        city.sendMessageAt(MicropolisMessage.FLOOD_REPORT, xx, yy);
        return true;
      }
    }
    return false;
  }
}
