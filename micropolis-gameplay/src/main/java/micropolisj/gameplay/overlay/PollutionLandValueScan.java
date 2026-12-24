// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.overlay;

import static micropolisj.foundation.map.LandmarkTiles.isLandmark;
import static micropolisj.foundation.map.TileConstants.DIRT;
import static micropolisj.foundation.map.TileConstants.LARGE_PARK;
import static micropolisj.foundation.map.TileConstants.RUBBLE;
import static micropolisj.foundation.map.TileConstants.WOODS2;
import static micropolisj.foundation.map.TileConstants.WOODS5;
import static micropolisj.foundation.map.TileConstants.getPollutionValue;
import static micropolisj.foundation.map.TileConstants.isConstructed;
import static micropolisj.foundation.map.TileConstants.isFountain;
import static micropolisj.foundation.map.TileConstants.isPublicBuilding;
import static micropolisj.foundation.map.TileConstants.isTree;

import java.util.random.RandomGenerator;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.view.OverlayView;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;
import micropolisj.gameplay.state.StateLayout;

/**
 * Rates the pollution (0-255) and the land value (0-250) of each part of the city and collects its
 * natural land features.
 */
final class PollutionLandValueScan implements Checkpointed {

  private static final int TERRAIN_VALUE = 15;

  /** A block of a hospital, church or stadium counts like a block of woods. */
  private static final int PUBLIC_BUILDING_VALUE = 15;

  /** What a tile of woods takes out of the pollution of its block. */
  private static final int WOODS_FILTER = 4;

  /** What a tile of a park takes out: a lawn or a fountain of the park tool. */
  private static final int PARK_FILTER = 8;

  private static final int MAX_POLLUTION = 255;
  private static final int NEGATIVE_POLLUTION_REPLACEMENT = 250;
  private static final int BASE_LAND_VALUE = 34;
  private static final int HIGH_CRIME = 190;
  private static final int CRIME_PENALTY = 20;
  private static final int MAX_LAND_VALUE = 250;

  /** The tiles from the center of the large park to its first and last one. */
  private static final int LARGE_PARK_REACH = 4;

  /** How much culture coverage is worth one point of land value. */
  private static final int CULTURE_PER_LAND_VALUE = 8;

  private final CityMap map;
  private final PopulationDensityScan population;
  private final RailNoise railNoise;
  private final WideRoadFumes wideRoadFumes;
  private final DistrictCenters districts;
  private final RandomGenerator random;
  private final CitySettings settings;

  @Getter(AccessLevel.PACKAGE)
  private final OverlayGrid pollution;

  @Getter(AccessLevel.PACKAGE)
  private final OverlayGrid landValue;

  /** What the museums add, spread in a circle around each like the coverage of a station. */
  @Getter(AccessLevel.PACKAGE)
  private final StationCoverage culture;

  private final LandValueDecline decline;

  private final OverlayGrid terrain;
  private final OverlayGrid features;
  private final OverlayGrid emitted;
  private final OverlayGrid smoothed;

  private final PollutionSpread spread;
  private final UnfilteredPollution unfiltered;

  @Getter private int pollutionAverage;
  @Getter private int landValueAverage;
  private int worstX;
  private int worstY;

  PollutionLandValueScan(
      CityMap map,
      PopulationDensityScan population,
      OverlayView trains,
      OverlayView cars,
      RandomGenerator random,
      CitySettings settings) {
    this.map = map;
    this.population = population;
    railNoise = new RailNoise(trains, settings);
    wideRoadFumes = new WideRoadFumes(cars);
    this.random = random;
    this.settings = settings;
    int width = map.getWidth();
    int height = map.getHeight();
    districts = new DistrictCenters(width, height);
    culture = new StationCoverage(map, () -> false);
    pollution = new OverlayGrid(width, height, OverlayGrid.HALF);
    landValue = new OverlayGrid(width, height, OverlayGrid.HALF);
    terrain = new OverlayGrid(width, height, OverlayGrid.QUARTER);
    features = new OverlayGrid(width, height, OverlayGrid.QUARTER);
    emitted = new OverlayGrid(width, height, OverlayGrid.HALF);
    smoothed = new OverlayGrid(width, height, OverlayGrid.HALF);
    decline = new LandValueDecline(width, height);
    spread = new PollutionSpread(settings, width, height);
    unfiltered = new UnfilteredPollution(spread, width, height);
  }

  /** The falling years of the land value of each cell, see {@link LandValueDecline}. */
  OverlayView getFallingYears() {
    return decline.getFallingYears();
  }

  /**
   * Takes over the averages of a city file until the next scan, and forgets the falling years,
   * which no file keeps; a checkpoint brings its own afterwards.
   */
  void restore(int landValueAverage, int pollutionAverage) {
    this.landValueAverage = landValueAverage;
    this.pollutionAverage = pollutionAverage;
    decline.forget();
  }

  CityLocation locationOfMaxPollution() {
    return new CityLocation(worstX, worstY);
  }

  /**
   * Updates the overlays. The land value reflects the pollution and terrain of the previous scan.
   */
  void scan(OverlayView crime, int cityTime) {
    features.clear();
    if (settings.has(CityRule.DISTRICT_CENTERS)) {
      districts.find(map);
    }
    if (settings.has(CityRule.CULTURE)) {
      culture.spread();
    }
    int total = 0;
    int count = 0;
    int size = landValue.getCellSize();
    for (int column = 0; column < landValue.getColumns(); column++) {
      for (int row = 0; row < landValue.getRows(); row++) {
        int x = column * size;
        int y = row * size;
        boolean developed = survey(column, row);
        int value = developed ? rate(column, row, crime.valueAt(x, y)) : 0;
        landValue.setCell(column, row, value);
        if (developed) {
          total += value;
          count++;
        }
      }
    }
    landValueAverage = count == 0 ? 0 : total / count;

    spread.spread(emitted, smoothed, cityTime);
    applyPollution(cityTime);

    Smoothing.blendTerrain(features, terrain);
    decline.observe(landValue, cityTime);
  }

  /**
   * Collects the emissions and natural features of a section.
   *
   * @return whether something is built in it
   */
  private boolean survey(int column, int row) {
    int size = emitted.getCellSize();
    int left = column * size;
    int top = row * size;
    int level = 0;
    int filtered = 0;
    boolean developed = false;
    boolean valuedBuildings = settings.has(CityRule.VALUED_PUBLIC_BUILDINGS);
    boolean greenFountains = settings.has(CityRule.FOUNTAINS_ARE_GREEN);
    boolean greenFilters = settings.has(CityRule.GREEN_FILTERS_POLLUTION);

    for (int x = left; x < left + size; x++) {
      for (int y = top; y < top + size; y++) {
        int tile = map.getTile(x, y);
        if (isBare(tile)) {
          continue;
        }
        if (greenFilters) {
          filtered += filteredBy(tile);
        }
        if (tile < RUBBLE) { // natural land features
          features.add(left, top, TERRAIN_VALUE);
          continue;
        }
        addValuedFeatures(tile, left, top, valuedBuildings, greenFountains);
        level +=
            getPollutionValue(tile)
                + railNoise.pollutionOf(tile, x, y)
                + wideRoadFumes.pollutionOf(tile, x, y);
        developed |= isConstructed(tile);
      }
    }

    if (greenFilters) {
      unfiltered.emit(column, row, Math.min(level, MAX_POLLUTION));
      level -= filtered;
    } else if (level < 0) {
      level = NEGATIVE_POLLUTION_REPLACEMENT;
    }
    emitted.setCell(column, row, Math.min(level, MAX_POLLUTION));
    return developed;
  }

  /** Whether nothing on the tile counts; a landmark counts like the bare land below it. */
  private static boolean isBare(int tile) {
    return tile == DIRT || isLandmark(tile);
  }

  private static int filteredBy(int tile) {
    if (isTree((char) tile)) {
      return WOODS_FILTER;
    }
    boolean park = (tile >= WOODS2 && tile <= WOODS5) || isFountain(tile) || isLargePark(tile);
    return park ? PARK_FILTER : 0;
  }

  private static boolean isLargePark(int tile) {
    return tile >= LARGE_PARK - LARGE_PARK_REACH && tile <= LARGE_PARK + LARGE_PARK_REACH;
  }

  /**
   * The public buildings and, with their rule, the fountains of a block add land value like woods.
   */
  private void addValuedFeatures(
      int tile, int left, int top, boolean valuedBuildings, boolean greenFountains) {
    if (valuedBuildings && isPublicBuilding(tile)) {
      features.add(left, top, PUBLIC_BUILDING_VALUE);
    }
    if (greenFountains && isFountain(tile)) {
      features.add(left, top, TERRAIN_VALUE);
    }
  }

  private int rate(int column, int row, int crime) {
    int size = landValue.getCellSize();
    int distance = population.distanceFromCenter(column, row);
    if (settings.has(CityRule.DISTRICT_CENTERS)) {
      distance = Math.min(distance, districts.distanceAt(column * size, row * size));
    }
    int value = (BASE_LAND_VALUE - distance) * 4;
    value += terrain.valueAt(column * size, row * size);
    value -= pollution.cellAt(column, row);
    if (settings.has(CityRule.CULTURE)) {
      value += culture.getCoverage().valueAt(column * size, row * size) / CULTURE_PER_LAND_VALUE;
    }
    if (crime > HIGH_CRIME) {
      value -= CRIME_PENALTY;
    }
    return Math.max(1, Math.min(MAX_LAND_VALUE, value));
  }

  private void applyPollution(int cityTime) {
    int total = 0;
    int count = 0;
    int max = 0;
    int size = pollution.getCellSize();
    for (int column = 0; column < pollution.getColumns(); column++) {
      for (int row = 0; row < pollution.getRows(); row++) {
        // woods may take out more than the block and its neighbors emit
        int value = Math.max(0, emitted.cellAt(column, row));
        pollution.setCell(column, row, value);
        if (value != 0) {
          count++;
          total += value;
          if (value > max || (value == max && random.nextInt(4) == 0)) {
            max = value;
            worstX = column * size;
            worstY = row * size;
          }
        }
      }
    }
    int blocks =
        settings.has(CityRule.GREEN_FILTERS_POLLUTION)
            ? unfiltered.spreadAndCount(cityTime)
            : count;
    pollutionAverage = blocks == 0 ? 0 : total / blocks;
  }

  @Override
  public void sync(StateCursor state) {
    pollution.sync(state);
    landValue.sync(state);
    terrain.sync(state);
    features.sync(state);
    emitted.sync(state);
    smoothed.sync(state);
    pollutionAverage = state.sync(pollutionAverage);
    landValueAverage = state.sync(landValueAverage);
    worstX = state.sync(worstX);
    worstY = state.sync(worstY);
    state.since(StateLayout.LAND_VALUE_DECLINE, decline, decline::forget);
  }
}
