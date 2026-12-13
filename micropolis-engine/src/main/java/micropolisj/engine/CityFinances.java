// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.engine;

import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.engine.census.BudgetCensus;
import micropolisj.engine.census.Census;
import micropolisj.engine.economy.BudgetBasis;
import micropolisj.engine.economy.BudgetCalculation;
import micropolisj.engine.economy.BudgetNumbers;
import micropolisj.engine.economy.CityBudget;
import micropolisj.engine.economy.TaxCollector;
import micropolisj.engine.overlay.OverlayScans;
import micropolisj.engine.statistics.FinancialHistory;

/** The money of a city: the taxes it collects, what it spends and what its budget allows. */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public final class CityFinances {

  @Getter private final CityBudget budget = new CityBudget();

  /** The results of the past tax years, the latest first. */
  @Getter(AccessLevel.PACKAGE)
  private final List<FinancialHistory> history = new ArrayList<>();

  private final TaxCollector taxCollector = new TaxCollector(budget);
  private final Census census;
  private final CitySettings settings;
  private final OverlayScans scans;
  private final CityEvents events;

  /** Calculates the current budget numbers. */
  BudgetNumbers generateBudget() {
    BudgetCensus counted = census.getBudgetCensus();
    return BudgetCalculation.calculate(
        new BudgetBasis(
            budget.getCityTax(),
            budget.getRoadPercent(),
            budget.getFirePercent(),
            budget.getPolicePercent(),
            counted.totalPop(),
            scans.getLandValueAverage(),
            settings.getOptions().gameLevel(),
            counted.roadTotal(),
            counted.railTotal(),
            counted.fireStationCount(),
            counted.policeCount(),
            budget.getTotalFunds()));
  }

  void spend(int amount) {
    budget.setTotalFunds(budget.getTotalFunds() - amount);
    events.fundsChanged();
  }

  /** Collects the share of the taxes that falls due in this week. */
  void collectPartial(int totalPopulation) {
    census.rememberForBudget(totalPopulation);
    taxCollector.collectPartial(generateBudget());
  }

  /** Closes the tax year. */
  void collect(int cityTime) {
    history.addFirst(taxCollector.collect(cityTime));
    events.fundsChanged();
  }
}
