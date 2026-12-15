// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.views.dialog;

import java.awt.BorderLayout;
import java.awt.Window;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.function.Supplier;
import javax.swing.JDialog;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.economy.BudgetControl;
import micropolisj.gameplay.economy.BudgetNumbers;
import micropolisj.presentation.client.text.GuiStrings;

/** Modal-style window around the {@link BudgetPanel}. */
public final class BudgetDialog extends JDialog {

  public BudgetDialog(
      Window owner, BudgetControl budget, Supplier<BudgetNumbers> forecast, CitySettings settings) {
    super(owner);
    setTitle(GuiStrings.STRINGS.getString("budgetdlg.title"));
    BudgetPanel panel = new BudgetPanel(budget, forecast, settings, this::dispose);
    add(panel, BorderLayout.CENTER);
    getRootPane().setDefaultButton(panel.getApplyButton());

    pack();
    setLocationRelativeTo(owner);
    // the close button of the window leaves like Esc
    setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
    addWindowListener(
        new WindowAdapter() {
          @Override
          public void windowClosing(WindowEvent event) {
            panel.cancel();
          }
        });
  }
}
