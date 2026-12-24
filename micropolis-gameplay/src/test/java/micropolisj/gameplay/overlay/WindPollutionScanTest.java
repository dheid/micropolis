// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.overlay;

import static micropolisj.foundation.map.TileConstants.FIRE;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.City;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The rule WIND_DRIFTS_POLLUTION: the wind carries the pollution one block downwind (#1329). */
class WindPollutionScanTest {

  /** A week in which the wind blows to the east, and one in which it blows to the north. */
  private static final int EAST_WIND_WEEK = 0;

  private static final int NORTH_WIND_WEEK = 12;

  /** The block of a single fire in the middle of the map. */
  private static final int COLUMN = 30;

  private static final int ROW = 25;

  private final CityParts parts = TownFixture.flatParts(1);

  private final City city = new City(parts);
  private final PollutionLandValueScan scan =
      new PollutionLandValueScan(
          parts.getMap(),
          new PopulationDensityScan(parts.getMap(), parts.getZones(), parts.getSettings()),
          new TrafficMap(parts.getMap().getWidth(), parts.getMap().getHeight()).getDensity(),
          new TrafficMap(parts.getMap().getWidth(), parts.getMap().getHeight()).getDensity(),
          city.getRandom(),
          city.getSettings());

  WindPollutionScanTest() {
    city.getSettings().setMode(GameMode.MODERN);
  }

  private void burn(int column) {
    int size = OverlayGrid.HALF;
    parts.getMap().setTile(column * size, ROW * size, FIRE);
  }

  private int pollutionOf(boolean rule, int week, int column, int row) {
    city.getSettings().switchRule(CityRule.WIND_DRIFTS_POLLUTION, /* on= */ rule);
    scan.scan(city.getMapSource().overlays().crime(), week);
    return scan.getPollution().cellAt(column, row);
  }

  @Test
  void carriesThePollutionOneBlockToTheEast() {
    burn(COLUMN);
    int atSource = pollutionOf(/* rule= */ false, EAST_WIND_WEEK, COLUMN, ROW);

    assertThat(pollutionOf(/* rule= */ true, EAST_WIND_WEEK, COLUMN + 1, ROW)).isEqualTo(atSource);
  }

  @Test
  void followsTheTurningWind() {
    burn(COLUMN);
    int atSource = pollutionOf(/* rule= */ false, NORTH_WIND_WEEK, COLUMN, ROW);

    assertThat(pollutionOf(/* rule= */ true, NORTH_WIND_WEEK, COLUMN, ROW - 1)).isEqualTo(atSource);
  }

  @Test
  void leavesThePollutionAroundItsSourceWithTheRuleOff() {
    burn(COLUMN);
    int west = pollutionOf(/* rule= */ false, EAST_WIND_WEEK, COLUMN - 1, ROW);

    assertThat(scan.getPollution().cellAt(COLUMN + 1, ROW)).isEqualTo(west);
  }

  @Test
  void countsTheBlocksOfTheAverageWithTheDriftToo() {
    burn(scan.getPollution().getColumns() - 1);
    city.getSettings().switchRule(CityRule.GREEN_FILTERS_POLLUTION, /* on= */ false);
    scan.scan(city.getMapSource().overlays().crime(), EAST_WIND_WEEK);
    int unfiltered = scan.getPollutionAverage();
    city.getSettings().switchRule(CityRule.GREEN_FILTERS_POLLUTION, /* on= */ true);

    scan.scan(city.getMapSource().overlays().crime(), EAST_WIND_WEEK);

    assertThat(scan.getPollutionAverage()).isEqualTo(unfiltered);
  }
}
