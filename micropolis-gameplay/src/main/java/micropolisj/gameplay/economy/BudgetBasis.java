// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.economy;

/** What the budget of a year is calculated from. */
public record BudgetBasis(
    int taxRate,
    double roadPercent,
    double firePercent,
    double policePercent,
    int population,
    int landValueAverage,
    int gameLevel,
    int roadTiles,
    int railTiles,
    int fireStations,
    int policeStations,
    int funds,
    ShortageSharing shortageSharing) {}
