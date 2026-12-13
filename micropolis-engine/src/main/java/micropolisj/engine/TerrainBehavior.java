// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.engine;

import static micropolisj.engine.map.TileConstants.BRWH;
import static micropolisj.engine.map.TileConstants.BRWV;
import static micropolisj.engine.map.TileConstants.CHANNEL;
import static micropolisj.engine.map.TileConstants.DIRT;
import static micropolisj.engine.map.TileConstants.FIRE;
import static micropolisj.engine.map.TileConstants.FLOOD;
import static micropolisj.engine.map.TileConstants.HBRDG0;
import static micropolisj.engine.map.TileConstants.HBRDG1;
import static micropolisj.engine.map.TileConstants.HBRDG2;
import static micropolisj.engine.map.TileConstants.HBRDG3;
import static micropolisj.engine.map.TileConstants.HBRIDGE;
import static micropolisj.engine.map.TileConstants.HTRFBASE;
import static micropolisj.engine.map.TileConstants.IZB;
import static micropolisj.engine.map.TileConstants.LTRFBASE;
import static micropolisj.engine.map.TileConstants.RIVER;
import static micropolisj.engine.map.TileConstants.ROADBASE;
import static micropolisj.engine.map.TileConstants.RUBBLE;
import static micropolisj.engine.map.TileConstants.VBRDG0;
import static micropolisj.engine.map.TileConstants.VBRDG1;
import static micropolisj.engine.map.TileConstants.VBRDG2;
import static micropolisj.engine.map.TileConstants.VBRDG3;
import static micropolisj.engine.map.TileConstants.VBRIDGE;
import static micropolisj.engine.map.TileConstants.WOODS5;
import static micropolisj.engine.map.TileConstants.isCombustible;
import static micropolisj.engine.map.TileConstants.isConductive;
import static micropolisj.engine.map.TileConstants.isOverWater;
import static micropolisj.engine.map.TileConstants.isZoneCenter;

import micropolisj.engine.economy.CityBudget;

class TerrainBehavior extends TileBehavior {
  private static final int[] TRAFFIC_DENSITY_TAB = {ROADBASE, LTRFBASE, HTRFBASE};
  private final TerrainKind behavior;
  private final Census census;
  private final CityBudget budget;
  private final OverlayScans scans;
  private final Disasters disasters;
  private final Sprites sprites;
  private final Zones zones;
  private final SpriteSpawner spawner;

  TerrainBehavior(CityParts parts, TerrainKind behavior) {
    super(parts);
    this.behavior = behavior;
    census = parts.getCensus();
    budget = parts.getFinances().getBudget();
    scans = parts.getScans();
    disasters = parts.getDisasters();
    sprites = parts.getSprites();
    zones = parts.getZones();
    spawner = parts.getSpawner();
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
      if (doBridge()) {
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

  /**
   * Called when the current tile is a road bridge over water. Handles the draw bridge. For the draw
   * bridge to appear, there must be a boat on the water, the boat must be within a certain distance
   * of the bridge, it must be where the map generator placed 'channel' tiles (these are tiles that
   * look just like regular river tiles but have a different numeric value), and you must be a
   * little lucky.
   *
   * @return true if the draw bridge is open; false otherwise
   */
  private boolean doBridge() {
    int[] hdx = {-2, 2, -2, -1, 0, 1, 2};
    int[] hdy = {-1, -1, 0, 0, 0, 0, 0};
    char[] hbrtab = {
      HBRDG1, HBRDG3,
      HBRDG0, RIVER,
      BRWH, RIVER,
      HBRDG2
    };
    char[] hbrtab2 = {
      RIVER, RIVER,
      HBRIDGE, HBRIDGE,
      HBRIDGE, HBRIDGE,
      HBRIDGE
    };

    int[] vdx = {0, 1, 0, 0, 0, 0, 1};
    int[] vdy = {-2, -2, -1, 0, 1, 2, 2};
    char[] vbrtab = {
      VBRDG0, VBRDG1,
      RIVER, BRWV,
      RIVER, VBRDG2,
      VBRDG3
    };
    char[] vbrtab2 = {
      VBRIDGE, RIVER,
      VBRIDGE, VBRIDGE,
      VBRIDGE, VBRIDGE,
      RIVER
    };

    if (getTile() == BRWV) {
      // vertical bridge, open
      if (getRandom().nextInt(4) == 0 && getBoatDis() > 340 / 16) {
        // close the bridge
        applyBridgeChange(vdx, vdy, vbrtab, vbrtab2);
      }
      return true;
    } else if (getTile() == BRWH) {
      // horizontal bridge, open
      if (getRandom().nextInt(4) == 0 && getBoatDis() > 340 / 16) {
        // close the bridge
        applyBridgeChange(hdx, hdy, hbrtab, hbrtab2);
      }
      return true;
    }

    if (getBoatDis() < 300 / 16 && getRandom().nextInt(8) == 0) {
      if ((getTile() & 1) == 0) {
        // horizontal bridge
        if (getYpos() > 0) {
          // look for CHANNEL tile just above
          // bridge. the CHANNEL tiles are only
          // found in the very center of the
          // river
          if (getMap().getTile(getXpos(), getYpos() - 1) == CHANNEL) {
            // open it up
            applyBridgeChange(hdx, hdy, hbrtab2, hbrtab);
            return true;
          }
        }
      } else {
        // vertical bridge
        if (getXpos() < getMap().getWidth() - 1) {
          // look for CHANNEL tile to right of
          // bridge. the CHANNEL tiles are only
          // found in the very center of the
          // river
          if (getMap().getTile(getXpos() + 1, getYpos()) == CHANNEL) {
            // vertical bridge, open it up
            applyBridgeChange(vdx, vdy, vbrtab2, vbrtab);
            return true;
          }
        }
      }
      return false;
    }

    return false;
  }

  /** Helper function for doBridge- it toggles the draw-bridge. */
  private void applyBridgeChange(int[] dx, int[] dy, char[] fromTab, char[] toTab) {
    // FIXME- a closed bridge with traffic on it is not
    // correctly handled by this subroutine, because the
    // the tiles representing traffic on a bridge do not match
    // the expected tile values of fromTab

    for (int z = 0; z < 7; z++) {
      int x = getXpos() + dx[z];
      int y = getYpos() + dy[z];
      if (getMap().testBounds(x, y)) {
        if (getMap().getTile(x, y) == fromTab[z] || getMap().getTile(x, y) == CHANNEL) {
          getMap().setTile(x, y, toTab[z]);
        }
      }
    }
  }

  /** Calculate how far away the boat currently is from the current tile. */
  private int getBoatDis() {
    int dist = 99_999;
    for (Sprite sprite : sprites.view()) {
      if (sprite.isVisible() && sprite.getKind() == SpriteKind.SHI) {
        int x = sprite.getX() / 16;
        int y = sprite.getY() / 16;
        int d = Math.abs(getXpos() - x) + Math.abs(getYpos() - y);
        dist = Math.min(d, dist);
      }
    }
    return dist;
  }

  private void doExplosion() {
    // clear AniRubble
    getMap().setTile(getXpos(), getYpos(), (char) (RUBBLE + getRandom().nextInt(4)));
  }
}
