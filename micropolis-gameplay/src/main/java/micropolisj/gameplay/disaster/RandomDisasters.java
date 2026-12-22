// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.disaster;

import static micropolisj.foundation.map.TileConstants.FIRE;
import static micropolisj.foundation.map.TileConstants.isArsonable;

import java.util.List;
import java.util.random.RandomGenerator;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.CityEvents;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.Disasters;
import micropolisj.gameplay.SimulationClock;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.overlay.OverlayScans;
import micropolisj.gameplay.overlay.StationCoverage;
import micropolisj.gameplay.setting.CityRule;

/** Lets disasters strike by chance, more often at higher difficulty. */
public final class RandomDisasters {
  /** One in how many simulation cycles has a disaster, by game level. */
  private static final int[] CHANCE_BY_LEVEL = {480, 240, 60};

  /** Only a polluted city attracts the monster. */
  private static final int MONSTER_POLLUTION = 60;

  /** The outcome of a strike that passes without a disaster. */
  private static final int NO_DISASTER = 4;

  private final CityMap map;
  private final CitySettings settings;
  private final OverlayScans scans;
  private final CityEvents events;
  private final Disasters disasters;
  private final SimulationClock clock;
  private final DisasterRespite respite;
  private final RandomGenerator random;

  /** The equally likely outcomes of a strike; one of them passes without a disaster. */
  private final List<Runnable> outcomes;

  public RandomDisasters(CityParts parts) {
    map = parts.getMap();
    settings = parts.getSettings();
    scans = parts.getScans();
    events = parts.getCityEvents();
    disasters = parts.getDisasters();
    clock = parts.getClock();
    respite = parts.getDisasters().getRespite();
    random = parts.getRandom();
    this.outcomes =
        List.of(
            this::setFire,
            this::setFire,
            disasters::flood,
            disasters::flood,
            () -> {},
            disasters::tornado,
            disasters::earthquake,
            this::provokeMonster,
            this::provokeMonster);
  }

  public void strike() {
    if (settings.getOptions().noDisasters()
        || (settings.has(CityRule.DISASTER_RESPITE) && respite.covers(clock.getCityTime()))
        || random.nextInt(CHANCE_BY_LEVEL[settings.getOptions().gameLevel()] + 1) != 0) {
      return;
    }
    int outcome = random.nextInt(outcomes.size());
    if (outcome != NO_DISASTER) {
      respite.setStruckAt(clock.getCityTime());
    }
    outcomes.get(outcome).run();
  }

  private void setFire() {
    int x = random.nextInt(map.getWidth());
    int y = random.nextInt(map.getHeight());

    if (isArsonable(map.getTile(x, y)) && !isFirePrevented(x, y)) {
      events.disasterStarting();
      map.setTile(x, y, (char) (FIRE + random.nextInt(8)));
      events.cityMessage(MicropolisMessage.FIRE_REPORT, new CityLocation(x, y));
    }
  }

  /** With the rule FIRE_PREVENTION, good fire coverage keeps a fire from breaking out. */
  private boolean isFirePrevented(int x, int y) {
    return settings.has(CityRule.FIRE_PREVENTION)
        && scans.getFireCoverage().getCoverage().valueAt(x, y) > StationCoverage.GOOD_COVERAGE;
  }

  private void provokeMonster() {
    if (scans.getPollutionAverage() > MONSTER_POLLUTION) {
      disasters.monster();
    }
  }
}
