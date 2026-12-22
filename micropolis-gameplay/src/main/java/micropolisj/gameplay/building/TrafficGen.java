// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.building;

import java.util.random.RandomGenerator;
import micropolisj.foundation.map.ZoneType;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.overlay.TrafficMap;
import micropolisj.gameplay.overlay.VisitMap;
import micropolisj.gameplay.route.CongestedRoads;
import micropolisj.gameplay.route.RouteSearch;
import micropolisj.gameplay.route.TripRoads;
import micropolisj.gameplay.route.TripSearches;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.sprite.Sprites;

/**
 * Contains the code for generating city traffic. A trip is a random walk as in the original, or the
 * cheapest route with {@link CityRule#CHEAPEST_ROUTES}, around jams with {@link
 * CityRule#CONGESTION_COSTS}. With {@link CityRule#TRIPS_USE_ALL_ROADS} it starts on whichever road
 * around the zone makes it cheapest. With {@link CityRule#VISITS_DRIVE_GROWTH} the end of a
 * cheapest route counts as a visit, and with {@link CityRule#FULL_DESTINATIONS} a destination full
 * of visits is passed over (see {@link TripSearches}).
 */
final class TrafficGen {
  private static final int MAX_TRAFFIC_DISTANCE = 30;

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
  private final int[] positions = new int[TripRoads.MAX_ROUTE_STEPS / 2];

  private final CitySettings settings;
  private final RouteSearch routes;

  private final TripRoads roads;
  private final TripSearches searches;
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
    roads = TripRoads.forCity(map, settings);
    searches = TripSearches.guided(roads, map, parts.getScans(), settings);
  }

  /** Whether a road or rail touches the zone, so that a trip has a place to start. */
  boolean isBesideRoad(int x, int y) {
    return roads.startAround(x, y) >= 0;
  }

  int makeTraffic(ZoneType sourceZone, int xpos, int ypos) {
    int arrived =
        settings.has(CityRule.CHEAPEST_ROUTES)
            ? driveCheapestRoute(sourceZone, xpos, ypos)
            : walk(sourceZone, xpos, ypos);
    if (arrived > 0) {
      // success; incr trafdensity
      setTrafficMem();
    }
    return arrived;
  }

  /** The random walk of the original: 1 for an arrival, 0 for none, -1 without a road. */
  private int walk(ZoneType sourceZone, int xpos, int ypos) {
    int start = roads.startAround(xpos, ypos); // look for road on this zone's perimeter
    if (start < 0) {
      return -1;
    }
    mapX = start % width;
    mapY = start / width;
    return tryDrive(sourceZone) ? 1 : 0;
  }

  /** Saves every second tile of the cheapest route, as the random walk does; returns as that. */
  private int driveCheapestRoute(ZoneType sourceZone, int xpos, int ypos) {
    int length = searches.searchAround(routes, sourceZone, xpos, ypos);
    positionCount = 0;
    for (int step = 2; step < length; step += 2) {
      positions[positionCount] = routes.routeY(step) * width + routes.routeX(step);
      positionCount++;
    }
    if (length > 0 && settings.has(CityRule.VISITS_DRIVE_GROWTH)) {
      visits.addVisit(routes.routeX(length - 1), routes.routeY(length - 1));
    }
    return Integer.signum(length);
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
        addTrip(tile);
      } else if (CongestedRoads.isRail(tile) && hasRailCapacity()) {
        traffic.addRailTrip(mapX, mapY);
      }
    }
  }

  /** The rule has an effect only with cheapest routes, not after the random walk. */
  private boolean hasRailCapacity() {
    return settings.has(CityRule.RAIL_CAPACITY) && settings.has(CityRule.CHEAPEST_ROUTES);
  }

  /** Counts a trip at the current position; a jam calls the police helicopter. */
  private void addTrip(int tile) {
    boolean jammed =
        CongestedRoads.isWideForTrips(tile, settings)
            ? traffic.addWideTrip(mapX, mapY, random)
            : traffic.addTrip(mapX, mapY, random);
    if (jammed) {
      sprites.sendCopterTo(mapX, mapY);
    }
  }

  private boolean tryDrive(ZoneType sourceZone) {
    lastdir = 5;
    positionCount = 0;

    int z = 0;
    while (z < MAX_TRAFFIC_DISTANCE) { // maximum distance to try
      if (tryGo(z)) {
        // got a road
        if (roads.isBesideDestination(sourceZone, mapX, mapY)) {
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

      if (roads.isPassable(mapX + DX[realdir], mapY + DY[realdir])) {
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
}
