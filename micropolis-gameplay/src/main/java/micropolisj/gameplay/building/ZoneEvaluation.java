// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.isIndustrialZone;
import static micropolisj.foundation.map.TileConstants.isZoneCenter;

import micropolisj.gameplay.CityMap;

/**
 * How attractive the place of a zone is, from the formulas of the original game. A score is between
 * -3000 and 3000: the higher it is, the more likely the zone grows.
 */
final class ZoneEvaluation {

  private static final int WORST_SCORE = -3000;

  /** Score of an industrial zone without road; the original punishes it less than other zones. */
  private static final int INDUSTRY_WITHOUT_ROAD_SCORE = -1000;

  private static final int SCORE_PER_LAND_VALUE = 32;
  private static final int SCORE_PER_VISIT = 4;

  /** Highest residential score before it is centered around zero. */
  private static final int BEST_RESIDENTIAL_VALUE = 6000;

  /** Clean land value below which a zone is built in the lowest of the four value classes. */
  private static final int LOWER_MIDDLE_CLASS_VALUE = 30;

  private static final int UPPER_MIDDLE_CLASS_VALUE = 80;
  private static final int UPPER_CLASS_VALUE = 150;

  /** How far past a limit the clean land value must be before a building is renovated. */
  private static final int RENOVATION_MARGIN = 10;

  /**
   * What each industrial zone nearby adds to the score of an industrial zone with {@code
   * INDUSTRIAL_CLUSTERS}: firms profit from each other's closeness. A first value.
   */
  private static final int INDUSTRY_NEIGHBOR_SCORE = 50;

  /**
   * The zones packed around one zone. All of them add 400, about the classic band of 350, so that a
   * full park is clearly favored while the demand still decides.
   */
  private static final int MOST_INDUSTRY_NEIGHBORS = 8;

  /** How far a neighbor may be in each direction: beside the zone, also across a road. */
  private static final int NEIGHBOR_DISTANCE = 4;

  private ZoneEvaluation() {}

  /**
   * @param traffic result of the traffic generation, negative if there is no road
   */
  static int residential(int traffic, int landValue, int pollution) {
    if (traffic < 0) {
      return WORST_SCORE;
    }

    int value = (landValue - pollution) * SCORE_PER_LAND_VALUE;
    return Math.clamp(value, 0, BEST_RESIDENTIAL_VALUE) + WORST_SCORE;
  }

  static int commercial(int traffic, int commercialRate) {
    return traffic < 0 ? WORST_SCORE : commercialRate;
  }

  /** Industry does not care about land value. */
  static int industrial(int traffic) {
    return traffic < 0 ? INDUSTRY_WITHOUT_ROAD_SCORE : 0;
  }

  /** The other industrial zone centers near the zone center at the given tile. */
  static int industrialNeighbors(CityMap map, int x, int y) {
    int neighbors = 0;
    for (int dy = -NEIGHBOR_DISTANCE; dy <= NEIGHBOR_DISTANCE; dy++) {
      for (int dx = -NEIGHBOR_DISTANCE; dx <= NEIGHBOR_DISTANCE; dx++) {
        if ((dx != 0 || dy != 0) && isIndustrialCenter(map, x + dx, y + dy)) {
          neighbors++;
        }
      }
    }
    return neighbors;
  }

  private static boolean isIndustrialCenter(CityMap map, int x, int y) {
    if (!map.testBounds(x, y)) {
      return false;
    }
    char tile = map.getTile(x, y);
    return isZoneCenter(tile) && isIndustrialZone(tile);
  }

  /** A score of an industrial zone raised by the industrial zones nearby. */
  static int clustered(int score, int neighbors) {
    return score + Math.min(neighbors, MOST_INDUSTRY_NEIGHBORS) * INDUSTRY_NEIGHBOR_SCORE;
  }

  /** A score raised by the trips that arrived lately, see {@code VisitMap}. */
  static int visited(int score, int visits) {
    return score + visits * SCORE_PER_VISIT;
  }

  /** The value class of residential and commercial buildings, from 0 (lowest) to 3 (highest). */
  static int landValueClass(int landValue, int pollution) {
    int cleanValue = landValue - pollution;
    if (cleanValue < LOWER_MIDDLE_CLASS_VALUE) {
      return 0;
    }
    if (cleanValue < UPPER_MIDDLE_CLASS_VALUE) {
      return 1;
    }
    if (cleanValue < UPPER_CLASS_VALUE) {
      return 2;
    }
    return 3;
  }

  /**
   * The value class that a standing building of the given class is renovated to: one step towards
   * the class of its place, and only when the clean land value is past a limit by a margin, so that
   * a building at a limit does not flip back and forth.
   */
  static int renovatedClass(int current, int landValue, int pollution) {
    if (landValueClass(landValue - RENOVATION_MARGIN, pollution) > current) {
      return current + 1;
    }
    if (landValueClass(landValue + RENOVATION_MARGIN, pollution) < current) {
      return current - 1;
    }
    return current;
  }
}
