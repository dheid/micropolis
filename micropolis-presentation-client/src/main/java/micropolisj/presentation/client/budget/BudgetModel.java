// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.budget;

import java.util.Optional;
import java.util.function.Supplier;
import lombok.Getter;
import micropolisj.gameplay.CityOptions;
import micropolisj.gameplay.economy.BudgetControl;
import micropolisj.gameplay.economy.BudgetNumbers;
import micropolisj.gameplay.economy.TaxAppeal;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.text.GameFormats;

/**
 * What the budget form shows (the rates the player chose, in whole percent, formatted amounts) and
 * takes (the chosen tax rate and funding levels). Changes take effect in the city at once; {@link
 * #cancel()} takes them back. A front end only renders it and forwards the input of the player.
 */
public final class BudgetModel {
  private static final int PERCENT_SCALE = 100;

  private final BudgetControl budget;
  private final Supplier<BudgetNumbers> forecast;
  private final BudgetRates originalRates;
  private final Supplier<CityOptions> options;
  private BudgetNumbers numbers;

  @Getter private int taxRate;
  @Getter private int roadPercent;
  @Getter private int policePercent;
  @Getter private int firePercent;

  /** Shows the budget as it is, without changing the funding of the city. */
  public BudgetModel(
      BudgetControl budget, Supplier<BudgetNumbers> forecast, Supplier<CityOptions> options) {
    this.budget = budget;
    this.options = options;
    this.forecast = forecast;
    originalRates = BudgetRates.from(budget);
    numbers = forecast.get();
    showChosenRates();
  }

  public void chooseTaxRate(int percent) {
    budget.chooseCityTax(percent);
    taxRate = percent;
    refresh();
  }

  public void fundRoads(int percent) {
    budget.fundRoads(percent / (double) PERCENT_SCALE);
    roadPercent = percent;
    refresh();
  }

  public void fundPoliceStations(int percent) {
    budget.fundPoliceStations(percent / (double) PERCENT_SCALE);
    policePercent = percent;
    refresh();
  }

  public void fundFireStations(int percent) {
    budget.fundFireStations(percent / (double) PERCENT_SCALE);
    firePercent = percent;
    refresh();
  }

  /** Takes back all changes of the rates. */
  public void cancel() {
    originalRates.restore(budget);
    refresh();
  }

  /** Takes back all changes and shows the original rates again. */
  public void reset() {
    cancel();
    showChosenRates();
  }

  /** The balance with the year that runs as the rates chosen now let it close. */
  public BalanceTable getBalance() {
    return BalanceTable.from(budget, numbers);
  }

  /** How the chosen tax rate moves the growth; only the modern mode tells it. */
  public Optional<TaxGrowth> getTaxGrowth() {
    CityOptions current = options.get();
    return current.mode() == GameMode.MODERN
        ? Optional.of(TaxGrowth.fromBonus(TaxAppeal.bonus(taxRate, current.gameLevel())))
        : Optional.empty();
  }

  public String getTaxRevenueText() {
    return GameFormats.funds(numbers.getTaxIncome());
  }

  public String getRoadRequestText() {
    return GameFormats.funds(numbers.getRoadRequest());
  }

  public String getRoadAllocationText() {
    return GameFormats.funds(numbers.getRoadFunded());
  }

  public String getPoliceRequestText() {
    return GameFormats.funds(numbers.getPoliceRequest());
  }

  public String getPoliceAllocationText() {
    return GameFormats.funds(numbers.getPoliceFunded());
  }

  public String getFireRequestText() {
    return GameFormats.funds(numbers.getFireRequest());
  }

  public String getFireAllocationText() {
    return GameFormats.funds(numbers.getFireFunded());
  }

  private void refresh() {
    numbers = forecast.get();
  }

  private void showChosenRates() {
    refresh();
    taxRate = numbers.getTaxRate();
    roadPercent = percent(numbers.getRoadPercent());
    policePercent = percent(numbers.getPolicePercent());
    firePercent = percent(numbers.getFirePercent());
  }

  private static int percent(double share) {
    return (int) Math.round(share * PERCENT_SCALE);
  }
}
