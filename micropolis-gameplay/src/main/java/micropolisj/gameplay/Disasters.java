// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay;

import static micropolisj.foundation.map.TileConstants.DIRT;
import static micropolisj.foundation.map.TileConstants.FIRE;
import static micropolisj.foundation.map.TileConstants.FLOOD;
import static micropolisj.foundation.map.TileConstants.LASTZONE;
import static micropolisj.foundation.map.TileConstants.NUCLEAR;
import static micropolisj.foundation.map.TileConstants.RADTILE;
import static micropolisj.foundation.map.TileConstants.RUBBLE;
import static micropolisj.foundation.map.TileConstants.isCombustible;
import static micropolisj.foundation.map.TileConstants.isFloodable;
import static micropolisj.foundation.map.TileConstants.isModernBuildingPart;
import static micropolisj.foundation.map.TileConstants.isRiverEdge;
import static micropolisj.foundation.map.TileConstants.isVulnerable;
import static micropolisj.foundation.map.TileConstants.isWideRoad;
import static micropolisj.foundation.map.TileConstants.isZoneCenter;

import java.util.ArrayList;
import java.util.List;
import java.util.random.RandomGenerator;
import lombok.Getter;
import lombok.Setter;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.view.SpriteKind;
import micropolisj.gameplay.disaster.AirCrash;
import micropolisj.gameplay.disaster.DisasterRespite;
import micropolisj.gameplay.disaster.RoamingDisasters;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import micropolisj.gameplay.overlay.OverlayScans;
import micropolisj.gameplay.sprite.SpriteSpawner;
import micropolisj.gameplay.sprite.Sprites;

/** Disasters that strike by chance or on the order of the player. */
public final class Disasters {
  private final CityMap map;
  private final RandomGenerator random;
  private final CityEvents events;
  private final MapEvents mapEvents;
  private final SpriteSpawner spawner;
  private final OverlayScans scans;
  private final RoamingDisasters roaming;
  private final Sprites sprites;

  private final AirCrash airplaneCrash;

  /** How long chance leaves the city alone after its last disaster. */
  @Getter private final DisasterRespite respite = new DisasterRespite();

  /** The number of turns the flood will last. */
  @Getter @Setter private int floodCnt;

  Disasters(CityParts parts) {
    map = parts.getMap();
    random = parts.getRandom();
    events = parts.getCityEvents();
    mapEvents = parts.getMapEvents();
    spawner = parts.getSpawner();
    sprites = parts.getSprites();
    airplaneCrash = new AirCrash(sprites);
    scans = parts.getScans();
    roaming = new RoamingDisasters(parts);
  }

  /** Lets a flood come to an end over time. */
  public void recede() {
    if (floodCnt > 0) {
      floodCnt--;
    }
  }

  public void meltdownAt(int xpos, int ypos) {
    events.disasterStarting();

    spawner.explode(xpos - 1, ypos - 1);
    spawner.explode(xpos - 1, ypos + 2);
    spawner.explode(xpos + 2, ypos - 1);
    spawner.explode(xpos + 2, ypos + 2);

    for (int x = xpos - 1; x < xpos + 3; x++) {
      for (int y = ypos - 1; y < ypos + 3; y++) {
        map.setTile(x, y, (char) (FIRE + random.nextInt(4)));
      }
    }

    for (int z = 0; z < 200; z++) {
      int x = xpos - 20 + random.nextInt(41);
      int y = ypos - 15 + random.nextInt(31);
      if (!map.testBounds(x, y)) {
        continue;
      }

      int t = map.getTile(x, y);
      if (isZoneCenter(t)) {
        continue;
      }
      if (isCombustible(t) || t == DIRT) {
        map.setTile(x, y, RADTILE);
      }
    }

    events.cityMessage(MicropolisMessage.MELTDOWN_REPORT, new CityLocation(xpos, ypos));
  }

  /** Shakes the city: destroys random tiles around the center and tells the listeners. */
  public void earthquake() {
    events.disasterStarting();
    events.citySound(Sound.EXPLOSION_LOW, new CityLocation(scans.getCenterX(), scans.getCenterY()));
    mapEvents.earthquakeStarted();

    events.cityMessage(
        MicropolisMessage.EARTHQUAKE_REPORT,
        new CityLocation(scans.getCenterX(), scans.getCenterY()));
    int time = random.nextInt(701) + 300;
    for (int z = 0; z < time; z++) {
      int x = random.nextInt(map.getWidth());
      int y = random.nextInt(map.getHeight());
      assert map.testBounds(x, y);

      if (isVulnerable(map.getTile(x, y))) {
        if (random.nextInt(4) == 0) {
          map.setTile(x, y, (char) (FIRE + random.nextInt(8)));
        } else {
          map.setTile(x, y, (char) (RUBBLE + random.nextInt(4)));
        }
      }
    }
  }

  /** Sets a random burnable tile on fire. */
  public void fire() {
    events.disasterStarting();
    // forty attempts at finding place to start fire
    for (int t = 0; t < 40; t++) {
      int x = random.nextInt(map.getWidth());
      int y = random.nextInt(map.getHeight());
      int tile = map.getTile(x, y);
      if (!isZoneCenter(tile) && isCombustible(tile) && isBurnableByDisaster(tile)) {
        map.setTile(x, y, (char) (FIRE + random.nextInt(8)));
        reportAt(MicropolisMessage.FIRE_REPORT, x, y);
        return;
      }
    }
  }

  private static boolean isBurnableByDisaster(int tile) {
    return (tile > 21 && tile < LASTZONE) || isModernBuildingPart(tile) || isWideRoad(tile);
  }

  /**
   * Force a meltdown to occur.
   *
   * @return true if a metldown was initiated.
   */
  public boolean meltdown() {
    List<CityLocation> candidates = new ArrayList<>();
    for (int y = 0; y < map.getHeight(); y++) {
      for (int x = 0; x < map.getWidth(); x++) {
        if (map.getTile(x, y) == NUCLEAR) {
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

  /**
   * Crashes the first airplane in the air.
   *
   * @return true if an airplane was found and crashed.
   */
  public boolean airCrash() {
    if (sprites.has(SpriteKind.AIR)) {
      events.disasterStarting();
    }
    return airplaneCrash.crash();
  }

  /** Lets a monster appear near the most polluted place. */
  public void monster() {
    events.disasterStarting();
    roaming.monster();
  }

  /** Lets a tornado appear at a random place. */
  public void tornado() {
    events.disasterStarting();
    roaming.tornado();
  }

  /** Floods the land next to a random river or coast tile. */
  public void flood() {
    events.disasterStarting();
    // the water spills over to the first floodable neighbor, north, east, south or west
    int[] dx = {0, 1, 0, -1};
    int[] dy = {-1, 0, 1, 0};
    for (int z = 0; z < 300; z++) {
      int x = random.nextInt(map.getWidth());
      int y = random.nextInt(map.getHeight());
      if (!isRiverEdge(map.getTile(x, y))) {
        continue;
      }
      for (int t = 0; t < dx.length; t++) {
        int xx = x + dx[t];
        int yy = y + dy[t];
        if (map.testBounds(xx, yy) && isFloodable(map.getTile(xx, yy))) {
          map.setTile(xx, yy, FLOOD);
          floodCnt = 30;
          reportAt(MicropolisMessage.FLOOD_REPORT, xx, yy);
          return;
        }
      }
    }
  }

  private void reportAt(MicropolisMessage message, int x, int y) {
    events.cityMessage(message, new CityLocation(x, y));
  }
}
