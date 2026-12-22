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

  /** No count of road changes, which are never negative: nothing was searched. */
  private static final int NOT_SEARCHED = -1;

  private final CityMap map;
  private final BooleanSupplier alongRoads;

  /** What the stations of the current cycle add, before and after spreading. */
  private final OverlayGrid stations;

  private final OverlayGrid spare;

  @Getter private final OverlayGrid coverage;

  private final StationList added = new StationList();
  private final StrengthSpread roads;

  /**
   * The stations and the road changes of the last search along roads. While both stay the same,
   * {@link #spare} and {@link #coverage} still hold what a new search would find, so none is made.
   * Derived, so no checkpoint keeps them.
   */
  private final StationList searched = new StationList();

  private int searchedRoadChanges = NOT_SEARCHED;

  StationCoverage(CityMap map, CitySettings settings) {
    this(map, () -> settings.has(CityRule.ROAD_BOUND_COVERAGE));
  }

  StationCoverage(CityMap map, BooleanSupplier alongRoads) {
    this(map, alongRoads, new RoadReach(map.getWidth(), map.getHeight()));
  }

  StationCoverage(CityMap map, BooleanSupplier alongRoads, StrengthSpread roads) {
    this.map = map;
    this.alongRoads = alongRoads;
    int width = map.getWidth();
    int height = map.getHeight();
    stations = new OverlayGrid(width, height, OverlayGrid.EIGHTH);
    spare = new OverlayGrid(width, height, OverlayGrid.EIGHTH);
    coverage = new OverlayGrid(width, height, OverlayGrid.EIGHTH);
    this.roads = roads;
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
    forgetSearch();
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
    forgetSearch();
  }

  private void spreadAlongRoads() {
    int roadChanges = map.getRoadChanges();
    if (roadChanges == searchedRoadChanges && added.holdsSameAs(searched)) {
      return;
    }
    searched.copyFrom(added);
    searchedRoadChanges = roadChanges;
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
    if (state.isReading()) {
      forgetSearch();
    }
  }

  private void forgetSearch() {
    searchedRoadChanges = NOT_SEARCHED;
  }
}
