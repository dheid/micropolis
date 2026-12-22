// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.economy;

import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.statistics.FinancialHistory;

/**
 * Saves up the taxes and the expenses of the services week by week and settles them once a year.
 */
@RequiredArgsConstructor
public final class TaxCollector {
  /** Weeks between two settlements. */
  public static final int TAXFREQ = 48;

  private final CityBudget budget;
  private final CityLoan loan;

  /** Books one week of the given yearly numbers and the interest of the debt of that week. */
  public void collectPartial(BudgetNumbers numbers) {
    loan.accrueWeek();
    budget.setTaxFund(budget.getTaxFund() + numbers.getTaxIncome());
    budget.setRoadFundEscrow(budget.getRoadFundEscrow() - numbers.getRoadFunded());
    budget.setFireFundEscrow(budget.getFireFundEscrow() - numbers.getFireFunded());
    budget.setPoliceFundEscrow(budget.getPoliceFundEscrow() - numbers.getPoliceFunded());

    budget.setTaxEffect(numbers.getTaxRate());
    budget.setRoadEffect(
        effect(CityBudget.FULL_ROAD_EFFECT, numbers.getRoadFunded(), numbers.getRoadRequest()));
    budget.setPoliceEffect(
        effect(
            CityBudget.FULL_STATION_EFFECT, numbers.getPoliceFunded(), numbers.getPoliceRequest()));
    budget.setFireEffect(
        effect(CityBudget.FULL_STATION_EFFECT, numbers.getFireFunded(), numbers.getFireRequest()));
  }

  private static int effect(int full, int funded, int requested) {
    return requested == 0 ? full : (int) Math.floor((double) full * funded / requested);
  }

  /**
   * Pays the saved up year into the funds and returns its entry for the history.
   *
   * <p>The expenses were booked while the money was there, but the player may have spent it since,
   * so the city pays no more than it has and the funds never drop below zero. The services come
   * first: the interest of a loan is paid from what is left, and the rest is added to the debt.
   */
  public FinancialHistory collect(int cityTime) {
    int revenue = budget.getTaxFund() / TAXFREQ;
    int booked =
        -(budget.getRoadFundEscrow() + budget.getFireFundEscrow() + budget.getPoliceFundEscrow())
            / TAXFREQ;
    int expenses = Math.min(booked, budget.getTotalFunds() + revenue);

    int cashBeforeInterest = budget.getTotalFunds() + revenue - expenses;
    int interest = loan.chargeInterest(Math.max(0, cashBeforeInterest));
    expenses += interest;

    budget.setCashFlow(revenue - expenses);
    budget.setTotalFunds(budget.getTotalFunds() + budget.getCashFlow());

    budget.setTaxFund(0);
    budget.setRoadFundEscrow(0);
    budget.setFireFundEscrow(0);
    budget.setPoliceFundEscrow(0);

    FinancialHistory year = new FinancialHistory();
    year.setCityTime(cityTime);
    year.setTaxIncome(revenue);
    year.setOperatingExpenses(expenses);
    year.setTotalFunds(budget.getTotalFunds());
    return year;
  }
}
