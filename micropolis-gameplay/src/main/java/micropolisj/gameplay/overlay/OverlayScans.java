// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.overlay;

import java.util.random.RandomGenerator;
import lombok.Getter;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.view.CityOverlays;
import micropolisj.foundation.view.OverlayView;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.MapEvents;
import micropolisj.gameplay.Zones;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;
import micropolisj.gameplay.state.StateLayout;
import micropolisj.gameplay.view.CityAverages;
import micropolisj.gameplay.view.TrafficCourse;

/** The overlays of a city and the scans that fill them, each tracking one aspect of the map. */
public final class OverlayScans implements CityAverages, Checkpointed {

  private final CityMap map;
  private final MapEvents events;
  private final PopulationDensityScan populationScan;
  private final PollutionLandValueScan landScan;
  private final CrimeScan crimes;
  private final HomePollution homePollution;

  /** The trust in the center of mass and the city halls beside it. */
  @Getter private final CityCenters centers;

  @Getter private final TrafficMap traffic;

  @Getter private final VisitMap visits;

  private final TrafficTrend trafficTrend;

  @Getter private final GrowthRateMap growthRate;

  @Getter private final StationCoverage fireCoverage;

  @Getter private final StationCoverage policeCoverage;

  /** Read-only views of the overlays for the front end. */
  @Getter private final CityOverlays views;

  @Getter private int crimeAverage;

  @Getter private int trafficAverage;

  /** Counts the times the traffic or the visits may have dropped, which relieves the trips. */
  @Getter private int tripReliefs;

  public OverlayScans(
      CityMap map,
      MapEvents events,
      Zones zones,
      GrowthRateMap growthRate,
      RandomGenerator random,
      CitySettings settings) {
    this.map = map;
    this.events = events;
    this.growthRate = growthRate;
    int width = map.getWidth();
    int height = map.getHeight();
    populationScan = new PopulationDensityScan(map, zones, settings);
    centers = populationScan.getCityCenters();
    traffic = new TrafficMap(width, height);
    landScan =
        new PollutionLandValueScan(
            map, populationScan, traffic.getRails(), traffic.getDensity(), random, settings);
    crimes = new CrimeScan(width, height, random);
    homePollution = new HomePollution(map, zones);
    visits = new VisitMap(width, height);
    trafficTrend = new TrafficTrend(traffic.getDensity());
    fireCoverage = new StationCoverage(map, settings);
    policeCoverage = new StationCoverage(map, settings);
    views =
        new CityOverlays(
            landScan.getPollution(),
            crimes.getCrime(),
            populationScan.getDensity(),
            growthRate.getRates(),
            fireCoverage.getCoverage(),
            policeCoverage.getCoverage(),
            landScan.getLandValue(),
            new TrafficView(map, traffic.getDensity(), traffic.getRails()),
            populationScan);
  }

  /**
   * For each cell of the land value how many years in a row, up to 255, its value fell by more than
   * 4; 0 where nothing is built. It is counted after the land value scan of the week in which the
   * year turns, so that it compares the values of that scan.
   */
  public OverlayView getLandValueDecline() {
    return landScan.getFallingYears();
  }

  /** What the museums add to the land value, not shown as an overlay. */
  public StationCoverage getCultureCoverage() {
    return landScan.getCulture();
  }

  /** The center of mass of the city as of the last population scan, in tiles. */
  public int getCenterX() {
    return populationScan.getCenterX();
  }

  public int getCenterY() {
    return populationScan.getCenterY();
  }

  @Override
  public int getPollutionAverage() {
    return landScan.getPollutionAverage();
  }

  @Override
  public int getHomePollutionAverage() {
    return homePollution.average(landScan.getPollution());
  }

  @Override
  public int getLandValueAverage() {
    return landScan.getLandValueAverage();
  }

  /** The land value at a place, 0 beyond the map. */
  public int getLandValue(int xpos, int ypos) {
    return map.testBounds(xpos, ypos) ? landScan.getLandValue().valueAt(xpos, ypos) : 0;
  }

  /** The traffic density at a place, 0 beyond the map; on a road only that of its cars. */
  public int getTrafficDensity(int xpos, int ypos) {
    return map.testBounds(xpos, ypos) ? views.trafficDensity().valueAt(xpos, ypos) : 0;
  }

  /** The density of the cars, without the trains of a rail in the same cell. */
  public OverlayView getCarDensity() {
    return traffic.getDensity();
  }

  /** The density of the trains, without the cars of a road in the same cell. */
  public OverlayView getRailDensity() {
    return traffic.getRails();
  }

  /** Whether the traffic at a place rises or eases, steady beyond the map. */
  public TrafficCourse getTrafficCourse(int xpos, int ypos) {
    return map.testBounds(xpos, ypos) ? trafficTrend.trendAt(xpos, ypos) : TrafficCourse.STEADY;
  }

  public int getCommercialRate(int xpos, int ypos) {
    return populationScan.getCommercialRate().valueAt(xpos, ypos);
  }

  public int getPopulationDensity(int xpos, int ypos) {
    return populationScan.getDensity().valueAt(xpos, ypos);
  }

  public CityLocation getLocationOfMaxPollution() {
    return landScan.locationOfMaxPollution();
  }

  public void scanPopulationDensity() {
    populationScan.scan();
    events.overlaysChanged();
  }

  /**
   * Rates pollution, terrain and land value.
   *
   * @param cityTime the city time in weeks, which the wind that carries the pollution follows
   */
  public void scanLand(int cityTime) {
    landScan.scan(crimes.getCrime(), cityTime);
    events.overlaysChanged();
  }

  /**
   * Rates the crime.
   *
   * @param unemploymentRating the unemployment that raises the crime, 0 where the rule {@code
   *     UNEMPLOYMENT_CRIME} is off
   */
  public void scanCrime(int unemploymentRating) {
    policeCoverage.spread();
    crimeAverage =
        crimes.scan(
            landScan.getLandValue(),
            populationScan.getDensity(),
            policeCoverage.getCoverage(),
            CrimeUnrest.forRating(unemploymentRating));
    events.overlaysChanged();
  }

  public void spreadFireCoverage() {
    fireCoverage.spread();
    events.overlaysChanged();
  }

  public void decayTraffic() {
    traffic.decay();
    trafficTrend.update(traffic.getDensity());
    visits.decay();
    tripReliefs++;
    events.overlaysChanged();
  }

  /** Forgets the stations, museums and city halls of the last map scan, which finds them again. */
  public void clearStations() {
    fireCoverage.clearStations();
    policeCoverage.clearStations();
    landScan.getCulture().clearStations();
    centers.clearHalls();
  }

  /** Stores the traffic average, which the evaluation and the advisor read. */
  public void updateTrafficAverage() {
    trafficAverage = measureTrafficAverage();
  }

  /** The traffic average of the map as it is now, without storing it. */
  public int measureTrafficAverage() {
    return TrafficMap.average(
        views.trafficDensity(), landScan.getLandValue(), map.getWidth(), map.getHeight());
  }

  /** Takes over the averages of a city file. */
  public void restore(int landValueAverage, int crimeAverage, int pollutionAverage) {
    landScan.restore(landValueAverage, pollutionAverage);
    this.crimeAverage = crimeAverage;
  }

  @Override
  public void sync(StateCursor state) {
    populationScan.sync(state);
    landScan.sync(state);
    crimes.sync(state);
    traffic.sync(state);
    state.since(StateLayout.VISITS, visits, visits::clear);
    state.since(StateLayout.TRAFFIC_TREND, trafficTrend, trafficTrend::clear);
    growthRate.sync(state);
    fireCoverage.sync(state);
    policeCoverage.sync(state);
    StationCoverage culture = landScan.getCulture();
    state.since(StateLayout.MUSEUMS, culture, culture::clear);
    state.since(StateLayout.CITY_HALLS, centers, centers::clearHalls);
    crimeAverage = state.sync(crimeAverage);
    trafficAverage = state.sync(trafficAverage);
    if (state.isReading()) {
      tripReliefs++;
    }
  }
}
