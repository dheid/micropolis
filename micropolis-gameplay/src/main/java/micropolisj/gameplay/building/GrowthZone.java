// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.building;

import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.foundation.map.ZoneType;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.census.Demand;
import micropolisj.gameplay.overlay.OverlayScans;
import micropolisj.gameplay.route.TripCheck;
import micropolisj.gameplay.route.TripOutcome;
import micropolisj.gameplay.route.ZoneVisits;
import micropolisj.gameplay.setting.CityRule;

/** Base of the residential, commercial and industrial zones, which grow and shrink. */
abstract class GrowthZone extends BuildingBehavior {

  /** Score of a zone without power, low enough that it can only shrink. */
  private static final int UNPOWERED_SCORE = -500;

  /** Width of the band around score 0 in which a zone may grow and shrink, as in the original. */
  private static final int CLASSIC_BAND = 350;

  /** With {@link CityRule#STEADY_ZONES} no score allows both. */
  private static final int STEADY_BAND = 0;

  /** Zones of which a step evaluates one in this many. */
  private static final int EVALUATION_ODDS = 8;

  private static final int GROWTH_RATE_SCALE = 4;

  /** A building due for renovation is renovated in one of this many steps, over about a year. */
  private static final int RENOVATION_ODDS = 6;

  /** Population change of one little house. */
  static final int ONE_HOUSE = 1;

  /** Population change of a full-size zone. */
  static final int FULL_ZONE = 8;

  /** Tiles of one zone picture; the pictures of a zone type follow each other. */
  static final int TILES_PER_ZONE = 9;

  private final TrafficGen traffic;

  @Getter(AccessLevel.PACKAGE)
  private final OverlayScans scans;

  @Getter(AccessLevel.PACKAGE)
  private final Demand demand;

  private final CitySettings settings;

  /** Holds the search arrays, so it is made once for all zones of this behavior. */
  private final TripCheck destinations;

  private final ZoneVisits visits;

  GrowthZone(CityParts parts) {
    super(parts);
    traffic = new TrafficGen(parts);
    scans = parts.getScans();
    demand = parts.getDemand();
    settings = parts.getSettings();
    destinations = new TripCheck(parts.getMap(), settings);
    visits = ZoneVisits.forCity(parts.getMap(), scans.getVisits(), settings);
  }

  /**
   * Sends traffic from the zone; the more people it has, the more likely.
   *
   * @return 1 if traffic passed or none was sent, 0 if it failed, -1 if no road was found
   */
  final int driveResult(int population, int populationOdds, ZoneType zoneType) {
    if (population <= getRandom().nextInt(populationOdds)) {
      return 1;
    }
    int result = traffic.makeTraffic(zoneType, getXpos(), getYpos());
    getCensus().getTrips().record(result);
    return result;
  }

  /** The score of a workplace with what the trips that arrive there add to it. */
  final int withVisits(int score) {
    return settings.has(CityRule.VISITS_DRIVE_GROWTH) && settings.has(CityRule.CHEAPEST_ROUTES)
        ? ZoneEvaluation.visited(score, visits.highestAround(getXpos(), getYpos()))
        : score;
  }

  /** Whether the rule of the modern mode is on; asked each time, because it can be switched. */
  final boolean has(CityRule rule) {
    return settings.has(rule);
  }

  /**
   * Whether a home or a factory may grow after trips that drove with this result, see {@link
   * #isDestinationRequired}.
   */
  final boolean isGrowthAllowedAfter(int drive) {
    return drive != 0 || !isDestinationRequired();
  }

  /**
   * Whether a home or a factory that is about to grow can reach a destination, also when it sent no
   * trip in this step. An empty zone may always be built on. It looks like the query does, records
   * nothing and draws no random number.
   */
  final boolean isDestinationInReach(int population, ZoneType zoneType) {
    return population == 0
        || !isDestinationRequired()
        || destinations.outcomeFor(zoneType, getXpos(), getYpos()) != TripOutcome.NO_DESTINATION;
  }

  /**
   * With {@link CityRule#REACHABLE_DESTINATIONS} homes and factories need a destination, but only
   * the cheapest routes tell a missing one from the chance of a random walk.
   */
  private boolean isDestinationRequired() {
    return settings.has(CityRule.REACHABLE_DESTINATIONS) && settings.has(CityRule.CHEAPEST_ROUTES);
  }

  /**
   * Whether the zone has what it needs to grow: power and, with {@link CityRule#ZONES_NEED_ROADS},
   * a road or rail beside it or a train station in reach.
   */
  final boolean isSupplied(boolean powered) {
    return powered
        && (!settings.has(CityRule.ZONES_NEED_ROADS) || traffic.isServed(getXpos(), getYpos()));
  }

  /**
   * Whether a zone without a road shrinks at once, as in the original, after trips with this
   * result; with {@link CityRule#ZONES_NEED_ROADS} it is evaluated like one without power instead.
   */
  final boolean isAbandoned(int drive) {
    return drive == -1 && !settings.has(CityRule.ZONES_NEED_ROADS);
  }

  final boolean isEvaluationDue() {
    return getRandom().nextInt(EVALUATION_ODDS) == 0;
  }

  /**
   * @param demand the valve of the zone type
   * @param location the score of the place, see {@link ZoneEvaluation}
   */
  final GrowthDecision decide(int demand, int location, boolean powered, boolean mayGrow) {
    int score = powered ? demand + location : UNPOWERED_SCORE;
    int band = settings.has(CityRule.STEADY_ZONES) ? STEADY_BAND : CLASSIC_BAND;
    return GrowthDecision.decide(score, mayGrow, band, getRandom());
  }

  final int pollution() {
    return scans.getViews().pollution().valueAt(getXpos(), getYpos());
  }

  final int landValue() {
    return scans.getLandValue(getXpos(), getYpos());
  }

  final int landValueClass() {
    return ZoneEvaluation.landValueClass(landValue(), pollution());
  }

  /**
   * The value class that a full-size building of the class {@code current} has after this step:
   * with {@link CityRule#BUILDINGS_FOLLOW_NEIGHBORHOOD} it sometimes moves towards the class of its
   * place, see {@link ZoneEvaluation#renovatedClass}.
   */
  final int renovatedClass(int current) {
    if (!has(CityRule.BUILDINGS_FOLLOW_NEIGHBORHOOD)) {
      return current;
    }
    int target = ZoneEvaluation.renovatedClass(current, landValue(), pollution());
    return target != current && getRandom().nextInt(RENOVATION_ODDS) == 0 ? target : current;
  }

  /**
   * Records a population change in the rate-of-growth map: +/- 1 is one little house, +/- 8 a
   * full-size zone.
   */
  final void recordGrowth(int amount) {
    scans.getGrowthRate().add(getXpos(), getYpos(), GROWTH_RATE_SCALE * amount);
  }
}
