// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.TileConstants;
import micropolisj.foundation.view.CityOverlays;
import micropolisj.foundation.view.FilterValue;
import micropolisj.foundation.view.ValueRange;
import micropolisj.foundation.view.ZoneFilter;
import org.junit.jupiter.api.Test;

/** The zone filter on the overlays of a played city. */
class ZoneFilterTownTest {

  private static List<CityLocation> zoneCentersPassing(City city, ZoneFilter filter) {
    CityOverlays overlays = city.getMapSource().overlays();
    CityMap map = city.getCityMap();
    List<CityLocation> passing = new ArrayList<>();
    for (int y = 0; y < map.getHeight(); y++) {
      for (int x = 0; x < map.getWidth(); x++) {
        if (TileConstants.isZoneCenter(map.getTile(x, y)) && filter.accepts(overlays, x, y)) {
          passing.add(new CityLocation(x, y));
        }
      }
    }
    return passing;
  }

  @Test
  void letsThroughExactlyTheZonesWhoseValuesLieInEveryRange() {
    City city = TownFixture.town(1);
    TownFixture.tick(city, 2000);
    ZoneFilter filter =
        ZoneFilter.open()
            .with(FilterValue.LAND_VALUE, new ValueRange(90, 250))
            .with(FilterValue.POLLUTION, new ValueRange(0, 15));
    assertThat(zoneCentersPassing(city, filter))
        .containsExactly(
            new CityLocation(29, 23), new CityLocation(41, 23), new CityLocation(53, 23));
  }
}
