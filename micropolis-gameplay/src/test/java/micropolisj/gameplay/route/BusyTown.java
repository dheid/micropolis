package micropolisj.gameplay.route;

import static micropolisj.foundation.map.TileConstants.COMCLR;
import static micropolisj.foundation.map.TileConstants.INDCLR;
import static micropolisj.foundation.map.TileConstants.LHRAIL;
import static micropolisj.foundation.map.TileConstants.RESCLR;
import static micropolisj.foundation.map.TileConstants.ROADS;
import static micropolisj.foundation.map.TileConstants.RUBBLE;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.foundation.map.ZoneType;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.GameMode;

/**
 * A town of the modern mode on a grid of roads and rails, whose zones send trips that fill roads
 * and destinations, while the traffic decays and tiles change, as in a game.
 */
final class BusyTown {

  private static final int BLOCK = 4;
  private static final int ROUNDS = 12;
  private static final int ROUNDS_PER_DECAY = 3;
  private static final int CHANGES = 6;
  private static final char[] ZONES = {RESCLR, COMCLR, INDCLR};
  private static final char[] CHANGED = {ROADS, LHRAIL, RUBBLE};

  private static final List<ZoneType> SOURCES = List.of(ZoneType.values());

  private final CityParts parts = TownFixture.flatParts(1);
  private final Random random = new Random(7);
  private final RouteSearch routes;
  private final TripSearches searches;

  /** The work of all searches. */
  @Getter(AccessLevel.PACKAGE)
  private long expandedCells;

  private BusyTown(boolean guided) {
    parts.getSettings().setMode(GameMode.MODERN);
    routes = new RouteSearch(parts.getMap().getWidth(), parts.getMap().getHeight());
    TripRoads roads = new TripRoads(parts.getMap());
    searches =
        guided
            ? TripSearches.guided(roads, parts.getMap(), parts.getScans(), parts.getSettings())
            : TripSearches.over(roads, parts.getMap(), parts.getScans(), parts.getSettings());
    build();
  }

  static BusyTown guided() {
    return new BusyTown(/* guided= */ true);
  }

  static BusyTown plain() {
    return new BusyTown(/* guided= */ false);
  }

  private void build() {
    for (int y = 0; y < parts.getMap().getHeight(); y++) {
      for (int x = 0; x < parts.getMap().getWidth(); x++) {
        if (x % BLOCK == 0 || y % BLOCK == 0) {
          parts.getMap().setTile(x, y, y % (3 * BLOCK) == 0 ? LHRAIL : ROADS);
        } else if (x % BLOCK == 2 && y % BLOCK == 2) {
          parts.getMap().setTile(x, y, ZONES[random.nextInt(ZONES.length)]);
        }
      }
    }
  }

  /** The routes of all trips of all rounds. */
  List<String> drive() {
    List<String> driven = new ArrayList<>();
    for (int round = 0; round < ROUNDS; round++) {
      for (int y = 2; y < parts.getMap().getHeight() - 2; y += BLOCK) {
        for (int x = 2; x < parts.getMap().getWidth() - 2; x += BLOCK) {
          driven.add(trip(x, y));
        }
      }
      change(round);
    }
    return driven;
  }

  private String trip(int x, int y) {
    ZoneType source = SOURCES.get(random.nextInt(SOURCES.size()));
    int length = searches.searchAround(routes, source, x, y);
    expandedCells += routes.getExpandedCells();
    StringBuilder driven = new StringBuilder();
    for (int step = 0; step < length; step++) {
      driven.append(routes.routeX(step)).append(',').append(routes.routeY(step)).append(' ');
      parts.getScans().getTraffic().addTrip(routes.routeX(step), routes.routeY(step), random);
    }
    if (length > 0) {
      parts.getScans().getVisits().addVisit(routes.routeX(length - 1), routes.routeY(length - 1));
    }
    return driven.toString();
  }

  private void change(int round) {
    if (round % ROUNDS_PER_DECAY == ROUNDS_PER_DECAY - 1) {
      parts.getScans().decayTraffic();
    }
    for (int change = 0; change < CHANGES; change++) {
      int x = random.nextInt(parts.getMap().getWidth());
      int y = random.nextInt(parts.getMap().getHeight() / BLOCK) * BLOCK;
      parts.getMap().setTile(x, y, CHANGED[random.nextInt(CHANGED.length)]);
    }
  }
}
