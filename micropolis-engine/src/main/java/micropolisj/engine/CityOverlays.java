// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.engine;

import micropolisj.engine.view.CityCenter;

/** The overlays of a city for the front end. */
public record CityOverlays(
    OverlayView pollution,
    OverlayView crime,
    OverlayView populationDensity,
    OverlayView growthRate,
    OverlayView fireCoverage,
    OverlayView policeCoverage,
    OverlayView landValue,
    OverlayView trafficDensity,
    CityCenter center) {}
