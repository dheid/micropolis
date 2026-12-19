// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.LASTRAIL;
import static micropolisj.foundation.map.TileConstants.POWERBASE;
import static micropolisj.foundation.map.TileConstants.RAILHPOWERV;
import static micropolisj.foundation.map.TileConstants.ROADBASE;

import java.util.random.RandomGenerator;
import micropolisj.foundation.map.ZoneType;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.overlay.TrafficMap;
import micropolisj.gameplay.sprite.Sprites;

/** Contains the code for generating city traffic. */
final class TrafficGen {
  private static final int MAX_TRAFFIC_DISTANCE = 30;
  private static final int[] PERIMETER_X = {-1, 0, 1, 2, 2, 2, 1, 0, -1, -2, -2, -2};
  private static final int[] PERIMETER_Y = {-2, -2, -2, -1, 0, 1, 2, 2, 2, 1, 0, -1};
  private static final int[] DX = {0, 1, 0, -1};
  private static final int[] DY = {-1, 0, 1, 0};
  private final CityMap map;
  private final RandomGenerator random;
  private final TrafficMap traffic;
  private final Sprites sprites;

  /**
   * The saved positions of the route as {@code y * width + x}, the last one saved at the end. A
   * position is saved for every odd step and each dead end removes one but adds 4 steps, so at most
   * half of the maximum distance is saved at once.
   */
  private final int[] positions = new int[MAX_TRAFFIC_DISTANCE];

  private final int width;
  private int positionCount;
  private int mapX;
  private int mapY;
  private int lastdir;

  TrafficGen(CityParts parts) {
    map = parts.getMap();
    width = map.getWidth();
    random = parts.getRandom();
    traffic = parts.getScans().getTraffic();
    sprites = parts.getSprites();
  }

  int makeTraffic(ZoneType sourceZone, int xpos, int ypos) {
    if (findPerimeterRoad(xpos, ypos)) // look for road on this zone's perimeter
    {
      if (tryDrive(sourceZone)) // attempt to drive somewhere
      {
        // success; incr trafdensity
        setTrafficMem();
        return 1;
      }

      return 0;
    } else {
      // no road found
      return -1;
    }
  }

  private void setTrafficMem() {
    while (positionCount > 0) {
      positionCount--;
      int position = positions[positionCount];
      mapX = position % width;
      mapY = position / width;
      assert map.testBounds(mapX, mapY);

      // check for road/rail
      int tile = map.getTile(mapX, mapY);
      if (tile >= ROADBASE && tile < POWERBASE) {
        addTrip();
      }
    }
  }

  /** Counts a trip at the current position; a jam calls the police helicopter. */
  private void addTrip() {
    if (traffic.addTrip(mapX, mapY, random)) {
      sprites.sendCopterTo(mapX, mapY);
    }
  }

  /** Looks for a road around the zone at the given position; traffic starts there. */
  boolean findPerimeterRoad(int xpos, int ypos) {
    mapX = xpos;
    mapY = ypos;
    for (int z = 0; z < 12; z++) {
      int tx = mapX + PERIMETER_X[z];
      int ty = mapY + PERIMETER_Y[z];

      if (roadTest(tx, ty)) {
        mapX = tx;
        mapY = ty;
        return true;
      }
    }
    return false;
  }

  private boolean roadTest(int tx, int ty) {
    if (!map.testBounds(tx, ty)) {
      return false;
    }

    char c = map.getTile(tx, ty);

    if (c < ROADBASE) {
      return false;
    } else if (c > LASTRAIL) {
      return false;
    } else {
      return c < POWERBASE || c >= RAILHPOWERV;
    }
  }

  private boolean tryDrive(ZoneType sourceZone) {
    lastdir = 5;
    positionCount = 0;

    int z = 0;
    while (z < MAX_TRAFFIC_DISTANCE) { // maximum distance to try
      if (tryGo(z)) {
        // got a road
        if (driveDone(sourceZone)) {
          // destination reached
          return true;
        }
        z++;
      } else {
        // deadend, try backing up
        if (positionCount == 0) {
          return false;
        } else {
          positionCount--;
          z += 4; // backing up costs extra distance
        }
      }
    }

    // gone maxdis
    return false;
  }

  private boolean tryGo(int z) {
    // random starting direction
    int rdir = random.nextInt(4);

    for (int d = rdir; d < rdir + 4; d++) {
      int realdir = d % 4;
      if (realdir == lastdir) {
        continue;
      }

      if (roadTest(mapX + DX[realdir], mapY + DY[realdir])) {
        mapX += DX[realdir];
        mapY += DY[realdir];
        lastdir = (realdir + 2) % 4;

        if (z % 2 != 0) {
          // save pos every other move
          positions[positionCount] = mapY * width + mapX;
          positionCount++;
        }

        return true;
      }
    }

    return false;
  }

  private boolean driveDone(ZoneType sourceZone) {
    for (int direction = 0; direction < 4; direction++) {
      int x = mapX + DX[direction];
      int y = mapY + DY[direction];
      if (map.testBounds(x, y) && sourceZone.isDestination(map.getTile(x, y))) {
        return true;
      }
    }
    return false;
  }
}
