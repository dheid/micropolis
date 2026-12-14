// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gui.dialog;

import static micropolisj.gui.text.GuiStrings.STRINGS;

import com.formdev.flatlaf.FlatClientProperties;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import micropolisj.engine.statistics.FinancialHistory;
import micropolisj.gui.platform.GridColumns;
import micropolisj.gui.platform.Spacing;
import micropolisj.gui.text.GameFormats;

/** The balance of the last two years, as the budget shows it. */
final class BalanceSheet {
  private static final String HEADER_STYLE =
      "font: $h4.font; foreground: $Micropolis.budgetHeader.foreground";
  private static final int SHOWN_YEARS = 2;

  private BalanceSheet() {}

  /**
   * @param history the finances of the past years, the latest first
   */
  static JComponent create(List<FinancialHistory> history) {
    JPanel balancePane = new JPanel(new GridBagLayout());
    balancePane.setBorder(Spacing.border(8, 24, 8, 24));

    addColumn(
        balancePane,
        column(0, 0.5, GridBagConstraints.LINE_START),
        headerLabel(STRINGS.getString("budgetdlg.period_ending")),
        new JLabel(STRINGS.getString("budgetdlg.cash_begin")),
        new JLabel(STRINGS.getString("budgetdlg.taxes_collected")),
        new JLabel(STRINGS.getString("budgetdlg.capital_expenses")),
        new JLabel(STRINGS.getString("budgetdlg.operating_expenses")),
        new JLabel(STRINGS.getString("budgetdlg.cash_end")));

    for (int i = 0; i < SHOWN_YEARS && i + 1 < history.size(); i++) {
      addYear(balancePane, i + 1, history.get(i), history.get(i + 1));
    }

    return balancePane;
  }

  private static void addYear(
      JPanel balancePane, int gridx, FinancialHistory f, FinancialHistory prior) {
    int cashFlow = f.getTotalFunds() - prior.getTotalFunds();
    int capExpenses = -(cashFlow - f.getTaxIncome() + f.getOperatingExpenses());

    addColumn(
        balancePane,
        column(gridx, 0.25, GridBagConstraints.LINE_END),
        headerLabel(GameFormats.date(f.getCityTime() - 1)),
        new JLabel(GameFormats.funds(prior.getTotalFunds())),
        new JLabel(GameFormats.funds(f.getTaxIncome())),
        new JLabel(GameFormats.funds(capExpenses)),
        new JLabel(GameFormats.funds(f.getOperatingExpenses())),
        new JLabel(GameFormats.funds(f.getTotalFunds())));
  }

  private static GridBagConstraints column(int gridx, double weightx, int anchor) {
    return GridColumns.column(gridx, weightx, anchor, Spacing.insets(1, 4, 1, 4));
  }

  private static JLabel headerLabel(String text) {
    JLabel label = new JLabel(text);
    label.putClientProperty(FlatClientProperties.STYLE, HEADER_STYLE);
    return label;
  }

  private static void addColumn(JPanel pane, GridBagConstraints column, JLabel... cells) {
    GridColumns grid = new GridColumns(column);
    for (int row = 0; row < cells.length; row++) {
      grid.add(pane, 0, row, cells[row]);
    }
  }
}
