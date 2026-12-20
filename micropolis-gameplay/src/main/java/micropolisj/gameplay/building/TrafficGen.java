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
import micropolisj.foundation.map.ZonePerimeter;
import micropolisj.foundation.map.ZoneType;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.overlay.TrafficMap;
import micropolisj.gameplay.overlay.VisitMap;
import micropolisj.gameplay.route.RouteGrid;
import micropolisj.gameplay.route.RouteSearch;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.sprite.Sprites;

/**
 * Contains the code for generating city traffic. A trip is a random walk as in the original, or the
 * cheapest route with {@link CityRule#CHEAPEST_ROUTES}, around jams with {@link
 * CityRule#CONGESTION_COSTS}. With {@link CityRule#VISITS_DRIVE_GROWTH} the end of a cheapest route
 * counts as a visit.
 */
final class TrafficGen {
  private static final int MAX_TRAFFIC_DISTANCE = 30;

  /** Twice the distance of the random walk, because a driver who knows the way gets further. */
  private static final int MAX_ROUTE_STEPS = 60;

  /** The cost of a tile of road or rail; above 1, so that other costs can be finer than a tile. */
  private static final int STEP_COST = 10;

  private static final int[] DX = {0, 1, 0, -1};
  private static final int[] DY = {-1, 0, 1, 0};
  private final CityMap map;
  private final RandomGenerator random;
  private final TrafficMap traffic;
  private final VisitMap visits;
  private final Sprites sprites;

  /**
   * The saved positions of the route as {@code y * width + x}, the last one saved at the end. A
   * position is saved for every odd step and each dead end removes one but adds 4 steps, so at most
   * half of the maximum distance is saved at once. The cheapest route saves half of its steps.
   */
  private final int[] positions = new int[MAX_ROUTE_STEPS / 2];

  private final CitySettings settings;
  private final RouteSearch routes;

  /** The roads and rails a trip from {@link #routeSource} can take. */
  private final RouteGrid roads =
      new RouteGrid() {
        @Override
        public int costOf(int x, int y) {
          return roadTest(x, y) ? STEP_COST : 0;
        }

        @Override
        public boolean isGoal(int x, int y) {
          return isBesideDestination(routeSource, x, y);
        }
      };

  private final RouteGrid congestedRoads;

  /** The zone type the current search starts from. */
  private ZoneType routeSource = ZoneType.RESIDENTIAL;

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
    visits = parts.getScans().getVisits();
    sprites = parts.getSprites();
    settings = parts.getSettings();
    routes = new RouteSearch(width, map.getHeight());
    congestedRoads = new CongestedRoads(roads, map, parts.getScans());
  }

  int makeTraffic(ZoneType sourceZone, int xpos, int ypos) {
    if (findPerimeterRoad(xpos, ypos)) // look for road on this zone's perimeter
    {
      if (drive(sourceZone)) // attempt to drive somewhere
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

  private boolean drive(ZoneType sourceZone) {
    return settings.has(CityRule.CHEAPEST_ROUTES)
        ? driveCheapestRoute(sourceZone)
        : tryDrive(sourceZone);
  }

  /** Saves every second tile of the cheapest route, as the random walk does. */
  private boolean driveCheapestRoute(ZoneType sourceZone) {
    routeSource = sourceZone;
    int length = searchRoute();
    positionCount = 0;
    for (int step = 2; step < length; step += 2) {
      positions[positionCount] = routes.routeY(step) * width + routes.routeX(step);
      positionCount++;
    }
    if (length > 0 && settings.has(CityRule.VISITS_DRIVE_GROWTH)) {
      visits.addVisit(routes.routeX(length - 1), routes.routeY(length - 1));
    }
    return length > 0;
  }

  private int searchRoute() {
    if (settings.has(CityRule.CONGESTION_COSTS)) {
      int length = routes.searchWithinSteps(mapX, mapY, congestedRoads, MAX_ROUTE_STEPS);
      // a jam changes the way of a trip, never whether it arrives
      if (length > 0) {
        return length;
      }
    }
    return routes.search(mapX, mapY, roads, MAX_ROUTE_STEPS * STEP_COST);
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
      if (CongestedRoads.carriesTraffic(tile)) {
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
    for (int z = 0; z < ZonePerimeter.SIZE; z++) {
      int tx = mapX + ZonePerimeter.columnOffset(z);
      int ty = mapY + ZonePerimeter.rowOffset(z);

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
        if (isBesideDestination(sourceZone, mapX, mapY)) {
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

  private boolean isBesideDestination(ZoneType sourceZone, int column, int row) {
    for (int direction = 0; direction < 4; direction++) {
      int x = column + DX[direction];
      int y = row + DY[direction];
      if (map.testBounds(x, y) && sourceZone.isDestination(map.getTile(x, y))) {
        return true;
      }
    }
    return false;
  }
}
