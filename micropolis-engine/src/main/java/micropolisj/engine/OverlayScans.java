// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.engine;

import java.util.random.RandomGenerator;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.engine.map.CityLocation;

/** The overlays of a city and the scans that fill them, each tracking one aspect of the map. */
final class OverlayScans {

  private final CityMap map;
  private final MapEvents events;
  private final PopulationDensityScan populationScan;
  private final PollutionLandValueScan landScan;
  private final CrimeScan crimes;

  @Getter(AccessLevel.PACKAGE)
  private final TrafficMap traffic;

  @Getter(AccessLevel.PACKAGE)
  private final GrowthRateMap growthRate;

  @Getter(AccessLevel.PACKAGE)
  private final StationCoverage fireCoverage;

  @Getter(AccessLevel.PACKAGE)
  private final StationCoverage policeCoverage;

  /** Read-only views of the overlays for the front end. */
  @Getter(AccessLevel.PACKAGE)
  private final CityOverlays views;

  @Getter(AccessLevel.PACKAGE)
  private int crimeAverage;

  @Getter(AccessLevel.PACKAGE)
  private int trafficAverage;

  OverlayScans(
      CityMap map,
      MapEvents events,
      Zones zones,
      GrowthRateMap growthRate,
      RandomGenerator random) {
    this.map = map;
    this.events = events;
    this.growthRate = growthRate;
    int width = map.getWidth();
    int height = map.getHeight();
    populationScan = new PopulationDensityScan(map, zones);
    landScan = new PollutionLandValueScan(map, populationScan, random);
    crimes = new CrimeScan(width, height, random);
    traffic = new TrafficMap(width, height);
    fireCoverage = new StationCoverage(width, height);
    policeCoverage = new StationCoverage(width, height);
    views =
        new CityOverlays(
            landScan.getPollution(),
            crimes.getCrime(),
            populationScan.getDensity(),
            growthRate.getRates(),
            fireCoverage.getCoverage(),
            policeCoverage.getCoverage());
  }

  /** The center of mass of the city as of the last population scan, in tiles. */
  int getCenterX() {
    return populationScan.getCenterX();
  }

  int getCenterY() {
    return populationScan.getCenterY();
  }

  int getPollutionAverage() {
    return landScan.getPollutionAverage();
  }

  int getLandValueAverage() {
    return landScan.getLandValueAverage();
  }

  /** The land value at a place, 0 beyond the map. */
  int getLandValue(int xpos, int ypos) {
    return map.testBounds(xpos, ypos) ? landScan.getLandValue().valueAt(xpos, ypos) : 0;
  }

  /** The traffic density at a place, 0 beyond the map. */
  int getTrafficDensity(int xpos, int ypos) {
    return map.testBounds(xpos, ypos) ? traffic.getDensity().valueAt(xpos, ypos) : 0;
  }

  int getCommercialRate(int xpos, int ypos) {
    return populationScan.getCommercialRate().valueAt(xpos, ypos);
  }

  int getPopulationDensity(int xpos, int ypos) {
    return populationScan.getDensity().valueAt(xpos, ypos);
  }

  CityLocation getLocationOfMaxPollution() {
    return landScan.locationOfMaxPollution();
  }

  void scanPopulationDensity() {
    populationScan.scan();
    events.overlaysChanged();
  }

  /** Rates pollution, terrain and land value. */
  void scanLand() {
    landScan.scan(crimes.getCrime());
    events.overlaysChanged();
  }

  void scanCrime() {
    policeCoverage.spread();
    crimeAverage =
        crimes.scan(
            landScan.getLandValue(), populationScan.getDensity(), policeCoverage.getCoverage());
    events.overlaysChanged();
  }

  void spreadFireCoverage() {
    fireCoverage.spread();
    events.overlaysChanged();
  }

  void decayTraffic() {
    traffic.decay();
    events.overlaysChanged();
  }

  /** Forgets the stations of the last map scan, which finds them again. */
  void clearStations() {
    fireCoverage.clearStations();
    policeCoverage.clearStations();
  }

  void updateTrafficAverage() {
    trafficAverage = traffic.average(landScan.getLandValue(), map.getWidth(), map.getHeight());
  }

  /** Takes over the averages of a city file. */
  void restore(int landValueAverage, int crimeAverage, int pollutionAverage) {
    landScan.restore(landValueAverage, pollutionAverage);
    this.crimeAverage = crimeAverage;
  }
}
