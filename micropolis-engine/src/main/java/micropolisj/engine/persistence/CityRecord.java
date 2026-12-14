// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.engine.persistence;

import lombok.With;
import micropolisj.engine.economy.TaxYear;
import micropolisj.engine.setting.Speed;

/**
 * The values of a city file besides the history and the map. The tax year is kept in a section
 * after the classic layout; a file without it starts an unbooked year. The file header is the one
 * that a classic edition wrote in front of the city.
 */
@With
public record CityRecord(
    int resPop,
    int comPop,
    int indPop,
    int resValve,
    int comValve,
    int indValve,
    int cityTime,
    int crimeRamp,
    int polluteRamp,
    int landValueAverage,
    int crimeAverage,
    int pollutionAverage,
    int gameLevel,
    int cityClass,
    int cityScore,
    int totalFunds,
    boolean autoBulldoze,
    boolean autoBudget,
    boolean autoGo,
    int cityTax,
    Speed simSpeed,
    double policePercent,
    double firePercent,
    double roadPercent,
    TaxYear taxYear,
    ClassicHeader fileHeader) {}
