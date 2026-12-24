// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.DIRT;
import static micropolisj.foundation.map.TileConstants.HTRFBASE;
import static micropolisj.foundation.map.TileConstants.LTRFBASE;
import static micropolisj.foundation.map.TileConstants.ROADBASE;
import static micropolisj.foundation.map.TileConstants.RUBBLE;
import static micropolisj.foundation.map.TileConstants.isCombustible;
import static micropolisj.foundation.map.TileConstants.isWideRoad;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.census.Census;
import micropolisj.gameplay.overlay.OverlayScans;
import micropolisj.gameplay.sprite.SpriteSpawner;

/** What roads, rails, fire, floods, radioactive waste and explosions do in a step. */
public class TerrainBehavior extends TileBehavior {
  private static final int[] TRAFFIC_DENSITY_TAB = {ROADBASE, LTRFBASE, HTRFBASE};
  private final TerrainKind behavior;
  private final Census census;
  private final OverlayScans scans;
  private final SpriteSpawner spawner;
  private final FireSpread fire;
  private final FloodSpread flood;
  private final TrackDecay decay;
  private final Drawbridge drawbridge;

  public TerrainBehavior(CityParts parts, TerrainKind behavior) {
    super(parts);
    this.behavior = behavior;
    census = parts.getCensus();
    scans = parts.getScans();
    spawner = parts.getSpawner();
    fire = new FireSpread(parts);
    flood = new FloodSpread(parts);
    decay = new TrackDecay(parts);
    drawbridge = new Drawbridge(parts);
  }

  @Override
  protected void apply() {
    switch (behavior) {
      case FIRE -> doFire();
      case FLOOD -> flood.flow(getXpos(), getYpos());
      case RADIOACTIVE -> doRadioactiveTile();
      case ROAD -> doRoad();
      case RAIL -> doRail();
      case EXPLOSION -> doExplosion();
    }
  }

  private void doFire() {
    census.count(CensusCounter.FIRE);
    fire.burn(getXpos(), getYpos());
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

    if (decay.decay(getXpos(), getYpos(), getTile())) {
      return;
    }

    if (!isCombustible(getTile())) // bridge
    {
      census.add(CensusCounter.ROAD, LoadedBudgetCensus.BRIDGE_SURCHARGE);
      if (drawbridge.operate(getXpos(), getYpos(), getTile())) {
        return;
      }
    }

    if (isWideRoad(getTile())) {
      // a second road for the fund, whatever its traffic
      census.count(CensusCounter.ROAD);
      showWideTraffic();
      return;
    }

    showTraffic();
  }

  private void showWideTraffic() {
    int density = scans.getTrafficDensity(getXpos(), getYpos());
    char shown = WideRoadTraffic.shownAt(getTile(), density);
    if (shown != getTile()) {
      getMap().setTile(getXpos(), getYpos(), shown);
    }
  }

  /** Shows the traffic of a normal road on its tile. */
  private void showTraffic() {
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
    int newLevel =
        trafficDensity < WideRoadTraffic.LIGHT ? 0 : trafficDensity < WideRoadTraffic.HEAVY ? 1 : 2;

    if (tden != newLevel) {
      int z = (getTile() - ROADBASE & 15) + TRAFFIC_DENSITY_TAB[newLevel];
      getMap().setTile(getXpos(), getYpos(), (char) z);
    }
  }

  /** Called when the current tile is railroad. */
  private void doRail() {
    census.count(CensusCounter.RAIL);
    spawner.generateTrain(getXpos(), getYpos());

    decay.decay(getXpos(), getYpos(), getTile());
  }

  private void doExplosion() {
    // clear AniRubble
    getMap().setTile(getXpos(), getYpos(), (char) (RUBBLE + getRandom().nextInt(4)));
  }
}
