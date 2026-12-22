// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.overlay;

import java.util.function.BooleanSupplier;
import lombok.Getter;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;
import micropolisj.gameplay.state.StateLayout;

/**
 * The area the fire or police stations of the city protect: a circle around each, or with {@link
 * CityRule#ROAD_BOUND_COVERAGE} what it reaches along roads. The culture of museums always spreads
 * in a circle.
 */
public final class StationCoverage implements Checkpointed {

  /** The coverage above which a department has a place well in hand. */
  public static final int GOOD_COVERAGE = 100;

  private static final int PASSES = 3;

  private final CityMap map;
  private final BooleanSupplier alongRoads;

  /** What the stations of the current cycle add, before and after spreading. */
  private final OverlayGrid stations;

  private final OverlayGrid spare;

  @Getter private final OverlayGrid coverage;

  private final StationList added = new StationList();
  private final RoadReach roads;

  StationCoverage(CityMap map, CitySettings settings) {
    this(map, () -> settings.has(CityRule.ROAD_BOUND_COVERAGE));
  }

  StationCoverage(CityMap map, BooleanSupplier alongRoads) {
    this.map = map;
    this.alongRoads = alongRoads;
    int width = map.getWidth();
    int height = map.getHeight();
    stations = new OverlayGrid(width, height, OverlayGrid.EIGHTH);
    spare = new OverlayGrid(width, height, OverlayGrid.EIGHTH);
    coverage = new OverlayGrid(width, height, OverlayGrid.EIGHTH);
    roads = new RoadReach(width, height);
  }

  public void addStation(int xpos, int ypos, int strength) {
    stations.add(xpos, ypos, strength);
    added.add(xpos, ypos, strength);
  }

  /** Forgets the stations, but keeps the coverage. */
  void clearStations() {
    stations.clear();
    added.clear();
  }

  /** Forgets the stations and the coverage. */
  void clear() {
    clearStations();
    spare.clear();
    coverage.clear();
  }

  void spread() {
    if (alongRoads.getAsBoolean()) {
      spreadAlongRoads();
    } else {
      smooth();
    }
  }

  private void smooth() {
    for (int pass = 0; pass < PASSES; pass++) {
      Smoothing.average(stations, spare);
      stations.swap(spare);
    }
    coverage.copyFrom(stations);
  }

  private void spreadAlongRoads() {
    spare.clear();
    for (int i = 0; i < added.getSize(); i++) {
      roads.spread(map, added.getColumn(i), added.getRow(i), added.getStrength(i), spare);
    }
    coverage.copyFrom(spare);
  }

  @Override
  public void sync(StateCursor state) {
    stations.sync(state);
    spare.sync(state);
    coverage.sync(state);
    state.since(StateLayout.STATION_LISTS, added, added::clear);
  }
}
