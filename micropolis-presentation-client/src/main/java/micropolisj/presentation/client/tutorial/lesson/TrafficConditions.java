// This file is part of MicropolisJ.
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.tutorial.lesson;

import micropolisj.foundation.map.TileConstants;
import micropolisj.foundation.map.TileView;
import micropolisj.foundation.view.OverlayView;
import micropolisj.presentation.client.tutorial.LessonReadings;
import micropolisj.presentation.client.tutorial.StepCondition;

/**
 * When the one road between the homes and the industry of the lesson city, columns 52 to 59, is no
 * longer crowded. It starts with eight road tiles there.
 */
final class TrafficConditions {
  private static final int FIRST_COLUMN = 52;
  private static final int LAST_COLUMN = 59;
  private static final int FIRST_ROW = 40;
  private static final int LAST_ROW = 60;
  private static final int ROAD_TILES_AT_START = LAST_COLUMN - FIRST_COLUMN + 1;
  // a railway needs a station at both ends
  private static final int STATIONS_OF_A_LINE = 2;
  // the mean traffic on the road tiles below which the lesson calls them calm
  private static final int CALM = 60;

  private TrafficConditions() {}

  /** Something was built to carry the traffic, and the roads are calm. */
  static StepCondition relieved() {
    return city -> isReliefBuilt(city) && meanTraffic(city) <= CALM;
  }

  static StepCondition stationWithoutPower() {
    return city -> Buildings.anyWithoutPower(city.tiles(), TileConstants.TRAIN_STATION);
  }

  /** Nothing leads from the homes to the industry any more. */
  static StepCondition roadGone() {
    return city -> roadTiles(city.tiles()) == 0 && !hasRailwayStations(city.tiles());
  }

  // another road, a wide road or a railway
  private static boolean isReliefBuilt(LessonReadings city) {
    return roadTiles(city.tiles()) > ROAD_TILES_AT_START
        || hasWideRoad(city.tiles())
        || hasRailwayStations(city.tiles());
  }

  private static boolean hasRailwayStations(TileView tiles) {
    return Buildings.centers(tiles, TileConstants.TRAIN_STATION).size() >= STATIONS_OF_A_LINE;
  }

  private static int roadTiles(TileView tiles) {
    int roads = 0;
    for (int y = FIRST_ROW; y <= LAST_ROW; y++) {
      for (int x = FIRST_COLUMN; x <= LAST_COLUMN; x++) {
        roads += TileConstants.isRoadAny(tiles.getTile(x, y)) ? 1 : 0;
      }
    }
    return roads;
  }

  private static boolean hasWideRoad(TileView tiles) {
    for (int y = FIRST_ROW; y <= LAST_ROW; y++) {
      for (int x = FIRST_COLUMN; x <= LAST_COLUMN; x++) {
        if (TileConstants.isWideRoad(tiles.getTile(x, y))) {
          return true;
        }
      }
    }
    return false;
  }

  private static double meanTraffic(LessonReadings city) {
    OverlayView traffic = city.overlays().trafficDensity();
    int roads = 0;
    int sum = 0;
    for (int y = FIRST_ROW; y <= LAST_ROW; y++) {
      for (int x = FIRST_COLUMN; x <= LAST_COLUMN; x++) {
        if (TileConstants.isRoadAny(city.tiles().getTile(x, y))) {
          roads++;
          sum += traffic.valueAt(x, y);
        }
      }
    }
    return roads == 0 ? 0 : (double) sum / roads;
  }
}
