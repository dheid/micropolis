// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.views.dialog;

import com.formdev.flatlaf.FlatClientProperties;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.util.List;
import java.util.ResourceBundle;
import javax.swing.JLabel;
import javax.swing.JPanel;
import micropolisj.gameplay.economy.BudgetControl;
import micropolisj.gameplay.statistics.FinancialHistory;
import micropolisj.presentation.client.text.GameFormats;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.subsystem.platform.Spacing;

/** The balance of the last two years in the budget form. */
final class BalanceTable {
  private static final String HEADER_STYLE =
      "font: $h4.font; foreground: $Micropolis.budgetHeader.foreground";
  private static final ResourceBundle STRINGS = GuiStrings.STRINGS;
  private static final int SHOWN_YEARS = 2;
  private static final List<String> ROWS =
      List.of(
          "budgetdlg.cash_begin",
          "budgetdlg.taxes_collected",
          "budgetdlg.capital_expenses",
          "budgetdlg.operating_expenses",
          "budgetdlg.cash_end");

  private BalanceTable() {}

  static JPanel create(BudgetControl budget) {
    JPanel table = new JPanel(new GridBagLayout());
    table.setBorder(Spacing.border(8, 24, 8, 24));

    addColumn(
        table,
        0,
        STRINGS.getString("budgetdlg.period_ending"),
        ROWS.stream().map(STRINGS::getString).toList());

    List<FinancialHistory> history = budget.getHistory();
    for (int i = 0; i < SHOWN_YEARS && i + 1 < history.size(); i++) {
      addYear(table, i + 1, history.get(i), history.get(i + 1));
    }
    return table;
  }

  private static void addYear(
      JPanel table, int column, FinancialHistory year, FinancialHistory prior) {
    int cashFlow = year.getTotalFunds() - prior.getTotalFunds();
    int capitalExpenses = -(cashFlow - year.getTaxIncome() + year.getOperatingExpenses());
    addColumn(
        table,
        column,
        GameFormats.date(year.getCityTime() - 1),
        List.of(
            GameFormats.funds(prior.getTotalFunds()),
            GameFormats.funds(year.getTaxIncome()),
            GameFormats.funds(capitalExpenses),
            GameFormats.funds(year.getOperatingExpenses()),
            GameFormats.funds(year.getTotalFunds())));
  }

  /** The first column names the rows, the others hold the numbers of one year. */
  private static void addColumn(JPanel table, int column, String header, List<String> cells) {
    GridBagConstraints constraints = new GridBagConstraints();
    constraints.insets = Spacing.insets(1, 4, 1, 4);
    constraints.gridx = column;
    constraints.gridy = 0;
    constraints.anchor = column == 0 ? GridBagConstraints.LINE_START : GridBagConstraints.LINE_END;
    constraints.weightx = column == 0 ? 0.5 : 0.25;

    JLabel headerLabel = new JLabel(header);
    headerLabel.putClientProperty(FlatClientProperties.STYLE, HEADER_STYLE);
    table.add(headerLabel, constraints);
    for (String cell : cells) {
      constraints.gridy++;
      addCell(table, cell, constraints);
    }
  }

  private static void addCell(JPanel table, String text, GridBagConstraints constraints) {
    table.add(new JLabel(text), constraints);
  }
}
