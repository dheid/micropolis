// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gui.dialog;

import java.awt.BorderLayout;
import java.awt.Window;
import java.awt.event.KeyEvent;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.KeyStroke;
import micropolisj.engine.Micropolis;
import micropolisj.gui.text.GuiStrings;

/** Modal-style window around the {@link BudgetPanel}. */
public final class BudgetDialog extends JDialog {

  public BudgetDialog(Window owner, Micropolis engine) {
    super(owner);
    setTitle(GuiStrings.STRINGS.getString("budgetdlg.title"));
    BudgetPanel panel = new BudgetPanel(engine, this::dispose);
    add(panel, BorderLayout.CENTER);
    getRootPane().setDefaultButton(panel.getApplyButton());

    setAutoRequestFocus(false);
    pack();
    setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    setLocationRelativeTo(owner);
    getRootPane()
        .registerKeyboardAction(
            evt -> dispose(),
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
            JComponent.WHEN_IN_FOCUSED_WINDOW);
  }
}
