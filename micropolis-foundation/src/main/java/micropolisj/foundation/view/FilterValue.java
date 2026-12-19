// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.foundation.view;

import static com.google.common.base.Preconditions.checkNotNull;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.MapState;

/**
 * The values of a city that the zone filter compares, each read from its overlay, with the ends of
 * its scale. A bound at an end of the scale does not limit, because some values grow beyond it (the
 * coverage of several stations, for example).
 */
@RequiredArgsConstructor
public enum FilterValue {
  POPULATION_DENSITY(MapState.POPDEN_OVERLAY, 0, 510),
  GROWTH_RATE(MapState.GROWTHRATE_OVERLAY, -200, 200),
  TRAFFIC_DENSITY(MapState.TRAFFIC_OVERLAY, 0, 240),
  POLLUTION(MapState.POLLUTE_OVERLAY, 0, 255),
  CRIME(MapState.CRIME_OVERLAY, 0, 250),
  LAND_VALUE(MapState.LANDVALUE_OVERLAY, 0, 250),
  POLICE_COVERAGE(MapState.POLICE_OVERLAY, 0, 1000),
  FIRE_COVERAGE(MapState.FIRE_OVERLAY, 0, 1000);

  /** The map that shows this value, whose name is the name of the value. */
  @Getter private final MapState mapState;

  @Getter private final int lowest;

  @Getter private final int highest;

  /** The range of the whole scale, which lets every value through. */
  public ValueRange fullRange() {
    return new ValueRange(lowest, highest);
  }

  private OverlayView overlayIn(CityOverlays overlays) {
    return switch (this) {
      case POPULATION_DENSITY -> overlays.populationDensity();
      case GROWTH_RATE -> overlays.growthRate();
      case TRAFFIC_DENSITY -> overlays.trafficDensity();
      case POLLUTION -> overlays.pollution();
      case CRIME -> overlays.crime();
      case LAND_VALUE -> overlays.landValue();
      case POLICE_COVERAGE -> overlays.policeCoverage();
      case FIRE_COVERAGE -> overlays.fireCoverage();
    };
  }

  /** Whether the value at this tile lies in the range. */
  boolean passes(ValueRange range, CityOverlays overlays, int xpos, int ypos) {
    checkNotNull(range);
    if (range.isOff()) {
      return true;
    }
    int measured = overlayIn(overlays).valueAt(xpos, ypos);
    return (range.minimum() <= lowest || measured >= range.minimum())
        && (range.maximum() >= highest || measured <= range.maximum());
  }
}
