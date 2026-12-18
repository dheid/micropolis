// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.
package micropolisj.presentation.client.budget;

import java.util.ArrayList;
import java.util.List;
import micropolisj.gameplay.economy.BudgetControl;
import micropolisj.gameplay.economy.BudgetNumbers;
import micropolisj.gameplay.statistics.FinancialHistory;
import micropolisj.presentation.client.text.GameFormats;
import micropolisj.presentation.client.text.GuiStrings;

/**
 * The balance as the budget form shows it: a column that names the rows, then the year that runs as
 * the budget expects it to close, then the last two closed years, the latest first.
 *
 * @param title the header above the names of the rows
 * @param rows the names of the rows
 * @param years one column per year
 */
public record BalanceTable(String title, List<String> rows, List<BalanceColumn> years) {
  private static final int SHOWN_YEARS = 2;
  private static final List<String> ROW_KEYS =
      List.of(
          "budgetdlg.cash_begin",
          "budgetdlg.taxes_collected",
          "budgetdlg.capital_expenses",
          "budgetdlg.operating_expenses",
          "budgetdlg.cash_end");

  public BalanceTable {
    rows = List.copyOf(rows);
    years = List.copyOf(years);
  }

  /**
   * The table of {@code budget}: the running year from the funds and the {@code expected} numbers
   * of the year, as the classic budget window showed it, then the closed years of its history.
   */
  public static BalanceTable from(BudgetControl budget, BudgetNumbers expected) {
    List<BalanceColumn> years = new ArrayList<>();
    years.add(expectedYear(budget.getTotalFunds(), expected));
    List<FinancialHistory> history = budget.getHistory();
    for (int i = 0; i < SHOWN_YEARS && i + 1 < history.size(); i++) {
      years.add(year(history.get(i), history.get(i + 1)));
    }
    return new BalanceTable(
        GuiStrings.STRINGS.getString("budgetdlg.period_ending"),
        ROW_KEYS.stream().map(GuiStrings.STRINGS::getString).toList(),
        years);
  }

  private static BalanceColumn expectedYear(int funds, BudgetNumbers expected) {
    int expenses = expected.getRoadFunded() + expected.getPoliceFunded() + expected.getFireFunded();
    return new BalanceColumn(
        GuiStrings.STRINGS.getString("budgetdlg.expected"),
        List.of(
            BalanceAmount.cash(funds),
            BalanceAmount.income(expected.getTaxIncome()),
            BalanceAmount.expense(0),
            BalanceAmount.expense(expenses),
            BalanceAmount.cash(funds + expected.getTaxIncome() - expenses)));
  }

  private static BalanceColumn year(FinancialHistory year, FinancialHistory prior) {
    int cashFlow = year.getTotalFunds() - prior.getTotalFunds();
    int capitalExpenses = -(cashFlow - year.getTaxIncome() + year.getOperatingExpenses());
    return new BalanceColumn(
        GameFormats.date(year.getCityTime() - 1),
        List.of(
            BalanceAmount.cash(prior.getTotalFunds()),
            BalanceAmount.income(year.getTaxIncome()),
            BalanceAmount.expense(capitalExpenses),
            BalanceAmount.expense(year.getOperatingExpenses()),
            BalanceAmount.cash(year.getTotalFunds())));
  }
}
