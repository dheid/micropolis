// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay;

import lombok.Getter;
import micropolisj.gameplay.census.BudgetCensus;
import micropolisj.gameplay.census.Census;
import micropolisj.gameplay.economy.BudgetBasis;
import micropolisj.gameplay.economy.BudgetCalculation;
import micropolisj.gameplay.economy.BudgetNumbers;
import micropolisj.gameplay.economy.CityBudget;
import micropolisj.gameplay.economy.CityLoan;
import micropolisj.gameplay.economy.ShortageSharing;
import micropolisj.gameplay.economy.TaxCollector;
import micropolisj.gameplay.overlay.OverlayScans;
import micropolisj.gameplay.setting.CityRule;

/** The money of a city: the taxes it collects, what it spends and what its budget allows. */
public final class CityFinances {

  @Getter private final CityBudget budget = new CityBudget();

  /** The loan of the city, which only the modern mode with the rule lends. */
  @Getter private final CityLoan loan;

  private final TaxCollector taxCollector;
  private final Census census;
  private final CitySettings settings;
  private final OverlayScans scans;
  private final CityEvents events;

  CityFinances(Census census, CitySettings settings, OverlayScans scans, CityEvents events) {
    this.census = census;
    this.settings = settings;
    this.scans = scans;
    this.events = events;
    loan = new CityLoan(budget, () -> settings.has(CityRule.MUNICIPAL_LOAN), events::fundsChanged);
    budget.setLoan(loan);
    taxCollector = new TaxCollector(budget, loan);
  }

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
            budget.getTotalFunds(),
            settings.has(CityRule.SHARED_SHORTAGE)
                ? ShortageSharing.SHARED
                : ShortageSharing.IN_ORDER));
  }

  public void spend(int amount) {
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
    budget.addToHistory(taxCollector.collect(cityTime));
    events.fundsChanged();
  }
}
