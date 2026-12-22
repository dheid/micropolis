// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay;

import static com.google.common.base.Preconditions.checkNotNull;

import java.util.random.RandomGenerator;
import lombok.Getter;
import micropolisj.gameplay.census.Advisor;
import micropolisj.gameplay.census.Census;
import micropolisj.gameplay.census.ChronicleRecorder;
import micropolisj.gameplay.census.CityReadings;
import micropolisj.gameplay.census.Demand;
import micropolisj.gameplay.overlay.GrowthRateMap;
import micropolisj.gameplay.overlay.OverlayScans;
import micropolisj.gameplay.sprite.SpriteSpawner;
import micropolisj.gameplay.sprite.Sprites;
import micropolisj.gameplay.statistics.History;

/**
 * The parts of a city that the simulation shares. Tile behaviors, sprites and disasters take the
 * parts they need from it when they are created, so that none of them depends on the whole city.
 */
@Getter
public final class CityParts {

  private final RandomGenerator random;
  private final CityEvents cityEvents = new CityEvents();
  private final MapEvents mapEvents = new MapEvents();
  private final CityMap map = new CityMap(CityMap.DEFAULT_WIDTH, CityMap.DEFAULT_HEIGHT, mapEvents);
  private final SimulationClock clock = new SimulationClock();

  /** Counts during the map scan; the tile behaviors add to it. */
  private final Census census = new Census();

  private final History history = new History();
  private final CitySettings settings = new CitySettings(cityEvents);
  private final Demand demand = new Demand();
  private final Sprites sprites = new Sprites();
  private final PowerGrid powerGrid = new PowerGrid(map, census, cityEvents, settings);
  private final Zones zones;
  private final OverlayScans scans;
  private final CityFinances finances;
  private final Advisor advisor;
  private final HistoryRecorder recorder;
  private final SpriteSpawner spawner;
  private final Disasters disasters;

  /** Answers what the query tool tells about a tile. */
  @Getter private final ZoneStatusQuery zoneStatus;

  /** Creates the parts of a city that takes its chance from the given generator. */
  CityParts(RandomGenerator random) {
    this.random = checkNotNull(random, "random");
    GrowthRateMap growthRate = new GrowthRateMap(map.getWidth(), map.getHeight());
    zones = new Zones(map, powerGrid, growthRate);
    scans = new OverlayScans(map, mapEvents, zones, growthRate, random, settings);
    finances = new CityFinances(census, settings, scans, cityEvents);
    advisor =
        new Advisor(
            new CityReadings(census, powerGrid, history),
            demand,
            finances.getBudget(),
            cityEvents,
            settings::has,
            () -> settings.getOptions().mode());
    recorder = new HistoryRecorder(this);
    spawner = new SpriteSpawner(this);
    disasters = new Disasters(this);
    zoneStatus = new ZoneStatusQuery(map, scans, demand, settings);
    cityEvents.subscribe(
        new ChronicleRecorder(
            history.getChronicle(), census, clock, finances.getBudget(), settings));
  }
}
