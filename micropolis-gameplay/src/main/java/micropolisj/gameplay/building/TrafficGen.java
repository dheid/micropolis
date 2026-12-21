// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.building;

import static com.google.common.base.Preconditions.checkNotNull;

import com.google.common.collect.Maps;
import java.util.EnumSet;
import java.util.Map;
import java.util.random.RandomGenerator;
import micropolisj.foundation.map.ZoneType;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.overlay.TrafficMap;
import micropolisj.gameplay.overlay.VisitMap;
import micropolisj.gameplay.route.RouteSearch;
import micropolisj.gameplay.route.TripRoads;
import micropolisj.gameplay.route.TripSearch;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.sprite.Sprites;

/**
 * Contains the code for generating city traffic. A trip is a random walk as in the original, or the
 * cheapest route with {@link CityRule#CHEAPEST_ROUTES}, around jams with {@link
 * CityRule#CONGESTION_COSTS}. With {@link CityRule#VISITS_DRIVE_GROWTH} the end of a cheapest route
 * counts as a visit, and with {@link CityRule#FULL_DESTINATIONS} a destination full of visits is
 * passed over (see {@link TripSearch}).
 */
final class TrafficGen {
  private static final int MAX_TRAFFIC_DISTANCE = 30;

  /** Twice the distance of the random walk, because a driver who knows the way gets further. */
  private static final int MAX_ROUTE_STEPS = 60;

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

  private final TripRoads roads;
  private final Map<ZoneType, TripSearch> searches;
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
    roads = new TripRoads(map);
    searches =
        Maps.toMap(
            EnumSet.allOf(ZoneType.class),
            source ->
                new TripSearch(
                    roads.gridFor(source),
                    new CongestedRoads(roads.gridFor(source), map, parts.getScans(), settings),
                    visits::valueAt));
  }

  int makeTraffic(ZoneType sourceZone, int xpos, int ypos) {
    int start = roads.startAround(xpos, ypos); // look for road on this zone's perimeter
    if (start >= 0) {
      mapX = start % width;
      mapY = start / width;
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
    int length = searchRoute(sourceZone);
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

  private int searchRoute(ZoneType sourceZone) {
    return checkNotNull(searches.get(sourceZone))
        .search(
            routes,
            mapX,
            mapY,
            MAX_ROUTE_STEPS,
            settings.has(CityRule.CONGESTION_COSTS),
            sendsOnFromFullDestinations());
  }

  /** Needs visits to be counted, because the visits tell which destination is full. */
  private boolean sendsOnFromFullDestinations() {
    return settings.has(CityRule.FULL_DESTINATIONS) && settings.has(CityRule.VISITS_DRIVE_GROWTH);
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
  private void addTrip() {
    if (traffic.addTrip(mapX, mapY, random)) {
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
