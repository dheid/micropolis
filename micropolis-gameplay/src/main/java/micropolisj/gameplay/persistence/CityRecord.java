// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.persistence;

import com.google.common.collect.Sets;
import java.util.List;
import java.util.Set;
import lombok.With;
import micropolisj.gameplay.economy.LoanBalance;
import micropolisj.gameplay.economy.TaxYear;
import micropolisj.gameplay.goal.GoalProgress;
import micropolisj.gameplay.run.RunState;
import micropolisj.gameplay.scenario.ScenarioProgress;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.setting.Speed;
import micropolisj.gameplay.statistics.ChronicleContent;
import org.jspecify.annotations.Nullable;

/**
 * The values of a city file besides the history and the map. The tax year and the scenario are kept
 * in sections after the classic layout; a file without them starts an unbooked year and plays no
 * scenario. The mode of the game with its rules and the chronicle are kept in sections too. The
 * file header is the one that a classic edition wrote in front of the city.
 *
 * @param scenario the scenario being played, {@code null} for an ordinary city
 * @param chronicle the important moments of the city, {@code null} for a file that keeps none
 * @param goals the goals the player chose, empty for a file that keeps none
 * @param run the run of the city, {@code null} for a city without one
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
    @Nullable ScenarioProgress scenario,
    @Nullable ChronicleContent chronicle,
    GameMode mode,
    Set<CityRule> rules,
    LoanBalance loan,
    List<GoalProgress> goals,
    @Nullable RunState run,
    ClassicHeader fileHeader) {

  public CityRecord {
    rules = Sets.immutableEnumSet(rules);
    goals = List.copyOf(goals);
  }
}
