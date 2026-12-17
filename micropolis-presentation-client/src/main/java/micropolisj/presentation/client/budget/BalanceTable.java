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
import micropolisj.gameplay.statistics.FinancialHistory;
import micropolisj.presentation.client.text.GameFormats;
import micropolisj.presentation.client.text.GuiStrings;

/**
 * The balance of the last two years as the budget form shows it: a column that names the rows, then
 * one column per year, the latest first.
 */
public record BalanceTable(List<BalanceColumn> columns) {
  private static final int SHOWN_YEARS = 2;
  private static final List<String> ROW_KEYS =
      List.of(
          "budgetdlg.cash_begin",
          "budgetdlg.taxes_collected",
          "budgetdlg.capital_expenses",
          "budgetdlg.operating_expenses",
          "budgetdlg.cash_end");

  public BalanceTable {
    columns = List.copyOf(columns);
  }

  /** The table of the history of {@code budget}; a city without a full year shows only the rows. */
  public static BalanceTable from(BudgetControl budget) {
    List<BalanceColumn> columns = new ArrayList<>();
    columns.add(
        new BalanceColumn(
            GuiStrings.STRINGS.getString("budgetdlg.period_ending"),
            ROW_KEYS.stream().map(GuiStrings.STRINGS::getString).toList()));
    List<FinancialHistory> history = budget.getHistory();
    for (int i = 0; i < SHOWN_YEARS && i + 1 < history.size(); i++) {
      columns.add(year(history.get(i), history.get(i + 1)));
    }
    return new BalanceTable(columns);
  }

  private static BalanceColumn year(FinancialHistory year, FinancialHistory prior) {
    int cashFlow = year.getTotalFunds() - prior.getTotalFunds();
    int capitalExpenses = -(cashFlow - year.getTaxIncome() + year.getOperatingExpenses());
    return new BalanceColumn(
        GameFormats.date(year.getCityTime() - 1),
        List.of(
            GameFormats.funds(prior.getTotalFunds()),
            GameFormats.funds(year.getTaxIncome()),
            GameFormats.funds(capitalExpenses),
            GameFormats.funds(year.getOperatingExpenses()),
            GameFormats.funds(year.getTotalFunds())));
  }
}
