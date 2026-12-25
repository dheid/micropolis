// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.economy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;
import micropolisj.gameplay.statistics.FinancialHistory;

/** Money of the city and the funding levels of its departments. */
public final class CityBudget implements BudgetControl, Checkpointed {
  /** The results of the past tax years, the latest first. */
  private final List<FinancialHistory> history = new ArrayList<>();

  private static final int DEFAULT_TAX = 7;

  /** The highest tax rate a mayor can choose, in percent. */
  public static final int MAX_TAX = 20;

  /** How well the roads are maintained at full funding. */
  static final int FULL_ROAD_EFFECT = 32;

  /** How well police and fire stations work at full funding. */
  static final int FULL_STATION_EFFECT = 1000;

  /** Leaves enough room below {@link Integer#MAX_VALUE} for the income still to come. */
  private static final int MAX_LOADED_FUNDS = 1_000_000_000;

  /** Keeps the sum of the three escrows of a loaded city within the range of an int. */
  private static final int MAX_LOADED_ESCROW = MAX_LOADED_FUNDS / 3;

  /**
   * The loan of the city, reachable here where the player manages the money. It lends nothing until
   * the finances of the city set their own.
   */
  @Getter @Setter private LoanControl loan = new CityLoan(this, () -> false, () -> {});

  /** The tax rate the player chose, in percent. */
  @Getter @Setter private int cityTax = DEFAULT_TAX;

  /** The share of the requested road funding the player grants, between 0 and 1. */
  @Getter @Setter private double roadPercent = 1.0;

  /** The share of the requested police funding the player grants, between 0 and 1. */
  @Getter @Setter private double policePercent = 1.0;

  /** The share of the requested fire department funding the player grants, between 0 and 1. */
  @Getter @Setter private double firePercent = 1.0;

  /** The tax rate the demand reacts to, taken over at the last collection. */
  @Getter
  @Setter(AccessLevel.PACKAGE)
  private int taxEffect = DEFAULT_TAX;

  /** Condition of the roads and rails, up to 32. */
  @Getter
  @Setter(AccessLevel.PACKAGE)
  private int roadEffect = FULL_ROAD_EFFECT;

  /** Strength of the police, up to 1000. */
  @Getter
  @Setter(AccessLevel.PACKAGE)
  private int policeEffect = FULL_STATION_EFFECT;

  /** Strength of the fire department, up to 1000. */
  @Getter
  @Setter(AccessLevel.PACKAGE)
  private int fireEffect = FULL_STATION_EFFECT;

  /** Net change of the funds in the last year. */
  @Getter
  @Setter(AccessLevel.PACKAGE)
  private int cashFlow;

  /** The amount of cash on hand. */
  @Getter @Setter private int totalFunds;

  /** Amount of taxes collected so far in the current financial period (in 1/TAXFREQ's). */
  @Getter @Setter private int taxFund;

  /** Amount of prepaid road maintenance (in 1/TAXFREQ's). */
  @Getter @Setter private int roadFundEscrow;

  /** Amount of prepaid fire station maintenance (in 1/TAXFREQ's). */
  @Getter @Setter private int fireFundEscrow;

  /** Amount of prepaid police station maintenance (in 1/TAXFREQ's). */
  @Getter @Setter private int policeFundEscrow;

  /** The results of the past tax years, the latest first. */
  @Override
  public List<FinancialHistory> getHistory() {
    return Collections.unmodifiableList(history);
  }

  /** Whether police and fire department both work at full strength. */
  public boolean hasFullStationStrength() {
    return policeEffect == FULL_STATION_EFFECT && fireEffect == FULL_STATION_EFFECT;
  }

  /** Remembers the result of the tax year that just ended. */
  public void addToHistory(FinancialHistory year) {
    history.addFirst(year);
  }

  /** The running tax year, as a city file keeps it. */
  public TaxYear getTaxYear() {
    return new TaxYear(
        taxFund,
        roadFundEscrow,
        fireFundEscrow,
        policeFundEscrow,
        cashFlow,
        taxEffect,
        roadEffect,
        policeEffect,
        fireEffect);
  }

  /** Takes over the running tax year of a loaded city; {@link #sanitizeLoaded} checks it. */
  public void restore(TaxYear year) {
    taxFund = year.taxFund();
    roadFundEscrow = year.roadFundEscrow();
    fireFundEscrow = year.fireFundEscrow();
    policeFundEscrow = year.policeFundEscrow();
    cashFlow = year.cashFlow();
    taxEffect = year.taxEffect();
    roadEffect = year.roadEffect();
    policeEffect = year.policeEffect();
    fireEffect = year.fireEffect();
  }

  /** City files are untrusted, so replace values the simulation can never produce. */
  public void sanitizeLoaded() {
    if (cityTax < 0 || cityTax > MAX_TAX) {
      cityTax = DEFAULT_TAX;
    }
    if (taxEffect < 0 || taxEffect > MAX_TAX) {
      taxEffect = cityTax;
    }
    totalFunds = Math.clamp(totalFunds, 0, MAX_LOADED_FUNDS);
    roadPercent = Math.clamp(roadPercent, 0.0, 1.0);
    firePercent = Math.clamp(firePercent, 0.0, 1.0);
    policePercent = Math.clamp(policePercent, 0.0, 1.0);
    sanitizeTaxYear();
  }

  private void sanitizeTaxYear() {
    taxFund = Math.clamp(taxFund, 0, MAX_LOADED_FUNDS);
    roadFundEscrow = Math.clamp(roadFundEscrow, -MAX_LOADED_ESCROW, 0);
    fireFundEscrow = Math.clamp(fireFundEscrow, -MAX_LOADED_ESCROW, 0);
    policeFundEscrow = Math.clamp(policeFundEscrow, -MAX_LOADED_ESCROW, 0);
    cashFlow = Math.clamp(cashFlow, -MAX_LOADED_FUNDS, MAX_LOADED_FUNDS);
    roadEffect = Math.clamp(roadEffect, 0, FULL_ROAD_EFFECT);
    policeEffect = Math.clamp(policeEffect, 0, FULL_STATION_EFFECT);
    fireEffect = Math.clamp(fireEffect, 0, FULL_STATION_EFFECT);
  }

  @Override
  public void chooseCityTax(int percent) {
    setCityTax(percent);
  }

  @Override
  public void fundRoads(double share) {
    setRoadPercent(share);
  }

  @Override
  public void fundFireStations(double share) {
    setFirePercent(share);
  }

  @Override
  public void fundPoliceStations(double share) {
    setPolicePercent(share);
  }

  /** The past tax years; the rest of the budget is in the city file. */
  @Override
  public void sync(StateCursor state) {
    int years = state.syncCount(history.size());
    if (state.isReading()) {
      history.clear();
      history.addAll(Stream.generate(FinancialHistory::new).limit(years).toList());
    }
    history.forEach(year -> year.sync(state));
  }
}
