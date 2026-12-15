// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.views.dialog;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.util.ResourceBundle;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.budget.BudgetOptionsModel;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.subsystem.platform.GridColumns;
import micropolisj.subsystem.platform.Spacing;

/** The options below the budget form, which take effect when the player continues. */
@RequiredArgsConstructor
final class BudgetOptions {
  private static final ResourceBundle STRINGS = GuiStrings.STRINGS;

  private final BudgetOptionsModel model;
  private final JCheckBox autoBudgetBtn = new JCheckBox(STRINGS.getString("budgetdlg.auto_budget"));
  private final JCheckBox pauseBtn = new JCheckBox(STRINGS.getString("budgetdlg.pause_game"));

  JComponent pane() {
    JPanel optionsPane = new JPanel(new GridBagLayout());
    optionsPane.setBorder(Spacing.border(8, 0, 0, 0));

    new GridColumns(column(0), column(1)).addRow(optionsPane, 0, autoBudgetBtn, pauseBtn);

    autoBudgetBtn.setSelected(model.isAutoBudget());
    pauseBtn.setSelected(model.isPaused());

    return optionsPane;
  }

  void apply() {
    model.apply(autoBudgetBtn.isSelected(), pauseBtn.isSelected());
  }

  private static GridBagConstraints column(int gridx) {
    return GridColumns.column(
        gridx, 0.5, GridBagConstraints.LINE_START, Spacing.insets(1, 4, 1, 4));
  }
}
