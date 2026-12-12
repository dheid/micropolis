// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gui;

import java.awt.BorderLayout;
import java.awt.Window;
import java.awt.event.KeyEvent;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.KeyStroke;
import javax.swing.WindowConstants;
import micropolisj.engine.Micropolis;

/** Modal-style window around the {@link BudgetPanel}. */
public class BudgetDialog extends JDialog {

  public BudgetDialog(Window owner, Micropolis engine) {
    super(owner);
    setTitle(MainWindow.strings.getString("budgetdlg.title"));
    add(new BudgetPanel(engine, this::dispose), BorderLayout.CENTER);

    setAutoRequestFocus(false);
    pack();
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
    setLocationRelativeTo(owner);
    getRootPane()
        .registerKeyboardAction(
            evt -> dispose(),
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
            JComponent.WHEN_IN_FOCUSED_WINDOW);
  }
}
