// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.engine.building;

import static micropolisj.engine.map.TileConstants.DIRT;
import static micropolisj.engine.map.TileConstants.FIRE;
import static micropolisj.engine.map.TileConstants.FLOOD;
import static micropolisj.engine.map.TileConstants.HTRFBASE;
import static micropolisj.engine.map.TileConstants.IZB;
import static micropolisj.engine.map.TileConstants.LTRFBASE;
import static micropolisj.engine.map.TileConstants.RIVER;
import static micropolisj.engine.map.TileConstants.ROADBASE;
import static micropolisj.engine.map.TileConstants.RUBBLE;
import static micropolisj.engine.map.TileConstants.WOODS5;
import static micropolisj.engine.map.TileConstants.isCombustible;
import static micropolisj.engine.map.TileConstants.isConductive;
import static micropolisj.engine.map.TileConstants.isOverWater;
import static micropolisj.engine.map.TileConstants.isZoneCenter;

import micropolisj.engine.CensusCounter;
import micropolisj.engine.CityParts;
import micropolisj.engine.Disasters;
import micropolisj.engine.Zones;
import micropolisj.engine.census.Census;
import micropolisj.engine.economy.CityBudget;
import micropolisj.engine.overlay.OverlayScans;
import micropolisj.engine.sprite.SpriteSpawner;

/** What roads, rails, fire, floods, radioactive waste and explosions do in a step. */
public class TerrainBehavior extends TileBehavior {
  private static final int[] TRAFFIC_DENSITY_TAB = {ROADBASE, LTRFBASE, HTRFBASE};
  private final TerrainKind behavior;
  private final Census census;
  private final CityBudget budget;
  private final OverlayScans scans;
  private final Disasters disasters;
  private final Zones zones;
  private final SpriteSpawner spawner;
  private final Drawbridge drawbridge;

  public TerrainBehavior(CityParts parts, TerrainKind behavior) {
    super(parts);
    this.behavior = behavior;
    census = parts.getCensus();
    budget = parts.getFinances().getBudget();
    scans = parts.getScans();
    disasters = parts.getDisasters();
    zones = parts.getZones();
    spawner = parts.getSpawner();
    drawbridge = new Drawbridge(parts);
  }

  @Override
  protected void apply() {
    switch (behavior) {
      case FIRE -> doFire();
      case FLOOD -> doFlood();
      case RADIOACTIVE -> doRadioactiveTile();
      case ROAD -> doRoad();
      case RAIL -> doRail();
      case EXPLOSION -> doExplosion();
    }
  }

  private void doFire() {
    census.count(CensusCounter.FIRE);

    // one in four times
    if (getRandom().nextInt(4) != 0) {
      return;
    }

    int[] dx = {0, 1, 0, -1};
    int[] dy = {-1, 0, 1, 0};

    for (int dir = 0; dir < 4; dir++) {
      if (getRandom().nextInt(8) == 0) {
        int xtem = getXpos() + dx[dir];
        int ytem = getYpos() + dy[dir];
        if (!getMap().testBounds(xtem, ytem)) {
          continue;
        }

        int c = getMap().getTile(xtem, ytem);
        if (isCombustible(c)) {
          if (isZoneCenter(c)) {
            zones.kill(xtem, ytem, c);
            if (c > IZB) { // explode
              spawner.explode(xtem, ytem);
            }
          }
          getMap().setTile(xtem, ytem, (char) (FIRE + getRandom().nextInt(4)));
        }
      }
    }

    int cov = scans.getFireCoverage().getCoverage().valueAt(getXpos(), getYpos());
    int rate = cov > 100 ? 1 : cov > 20 ? 2 : cov == 0 ? 10 : 3;

    if (getRandom().nextInt(rate + 1) == 0) {
      getMap().setTile(getXpos(), getYpos(), (char) (RUBBLE + getRandom().nextInt(4)));
    }
  }

  /** Called when the current tile is a flooding tile. */
  private void doFlood() {
    int[] dx = {0, 1, 0, -1};
    int[] dy = {-1, 0, 1, 0};

    if (disasters.getFloodCnt() == 0) {
      if (getRandom().nextInt(16) == 0) {
        getMap().setTile(getXpos(), getYpos(), DIRT);
      }
    } else {
      for (int z = 0; z < 4; z++) {
        if (getRandom().nextInt(8) == 0) {
          int xx = getXpos() + dx[z];
          int yy = getYpos() + dy[z];
          if (getMap().testBounds(xx, yy)) {
            int t = getMap().getTile(xx, yy);
            if (isCombustible(t) || t == DIRT || (t >= WOODS5 && t < FLOOD)) {
              if (isZoneCenter(t)) {
                zones.kill(xx, yy, t);
              }
              getMap().setTile(xx, yy, (char) (FLOOD + getRandom().nextInt(3)));
            }
          }
        }
      }
    }
  }

  /** Called when the current tile is a radioactive tile. */
  private void doRadioactiveTile() {
    if (getRandom().nextInt(4096) == 0) {
      // radioactive decay
      getMap().setTile(getXpos(), getYpos(), DIRT);
    }
  }

  /** Called when the current tile is a road tile. */
  private void doRoad() {
    census.count(CensusCounter.ROAD);

    if (budget.getRoadEffect() < 30) {
      // deteriorating roads
      if (getRandom().nextInt(512) == 0) {
        if (!isConductive(getTile())) {
          if (budget.getRoadEffect() < getRandom().nextInt(32)) {
            if (isOverWater(getTile())) {
              getMap().setTile(getXpos(), getYpos(), RIVER);
            } else {
              getMap().setTile(getXpos(), getYpos(), (char) (RUBBLE + getRandom().nextInt(4)));
            }
            return;
          }
        }
      }
    }

    if (!isCombustible(getTile())) // bridge
    {
      census.add(CensusCounter.ROAD, 4);
      if (drawbridge.operate(getXpos(), getYpos(), getTile())) {
        return;
      }
    }

    int tden;
    if (getTile() < LTRFBASE) {
      tden = 0;
    } else if (getTile() < HTRFBASE) {
      tden = 1;
    } else {
      census.count(CensusCounter.ROAD);
      tden = 2;
    }

    int trafficDensity = scans.getTrafficDensity(getXpos(), getYpos());
    int newLevel = trafficDensity < 64 ? 0 : trafficDensity < 192 ? 1 : 2;

    if (tden != newLevel) {
      int z = (getTile() - ROADBASE & 15) + TRAFFIC_DENSITY_TAB[newLevel];
      getMap().setTile(getXpos(), getYpos(), (char) z);
    }
  }

  /** Called when the current tile is railroad. */
  private void doRail() {
    census.count(CensusCounter.RAIL);
    spawner.generateTrain(getXpos(), getYpos());

    if (budget.getRoadEffect() < 30) { // deteriorating rail
      if (getRandom().nextInt(512) == 0) {
        if (!isConductive(getTile())) {
          if (budget.getRoadEffect() < getRandom().nextInt(32)) {
            if (isOverWater(getTile())) {
              getMap().setTile(getXpos(), getYpos(), RIVER);
            } else {
              getMap().setTile(getXpos(), getYpos(), (char) (RUBBLE + getRandom().nextInt(4)));
            }
          }
        }
      }
    }
  }

  private void doExplosion() {
    // clear AniRubble
    getMap().setTile(getXpos(), getYpos(), (char) (RUBBLE + getRandom().nextInt(4)));
  }
}
