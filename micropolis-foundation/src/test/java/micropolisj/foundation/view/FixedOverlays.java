// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.foundation.view;

/** Overlays with one value set everywhere and 0 in the others, for tests of the zone filter. */
final class FixedOverlays {

  private static final CityCenter NO_CENTER =
      new CityCenter() {
        @Override
        public int getCenterX() {
          return 0;
        }

        @Override
        public int getCenterY() {
          return 0;
        }
      };

  private FixedOverlays() {}

  static CityOverlays measuring(FilterValue set, int value) {
    return new CityOverlays(
        overlay(FilterValue.POLLUTION, set, value),
        overlay(FilterValue.CRIME, set, value),
        overlay(FilterValue.POPULATION_DENSITY, set, value),
        overlay(FilterValue.GROWTH_RATE, set, value),
        overlay(FilterValue.FIRE_COVERAGE, set, value),
        overlay(FilterValue.POLICE_COVERAGE, set, value),
        overlay(FilterValue.LAND_VALUE, set, value),
        overlay(FilterValue.TRAFFIC_DENSITY, set, value),
        NO_CENTER);
  }

  private static OverlayView overlay(FilterValue each, FilterValue set, int value) {
    return new UniformOverlay(each == set ? value : 0);
  }
}
