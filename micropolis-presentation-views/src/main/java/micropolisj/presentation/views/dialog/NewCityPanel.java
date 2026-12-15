// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.views.dialog;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.function.Supplier;
import javax.swing.AbstractAction;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import lombok.Getter;
import micropolisj.presentation.client.newcity.NewCityActions;
import micropolisj.presentation.client.newcity.NewMap;
import micropolisj.subsystem.platform.Browser;
import micropolisj.subsystem.platform.Spacing;

/**
 * Content of the "new city" window: founding a city on the left, continuing or opening one on the
 * right, the two parts set apart by a line. Free of window code, so it can be tested without a
 * display; {@link NewCityDialog} hosts it.
 */
public final class NewCityPanel extends JPanel {
  private static final String DISMISS_ACTION = "dismiss";
  private static final int MARGIN = 16;
  private static final int COLUMN_GAP = 24;

  private final boolean showCancelOption;
  private final Runnable onLeave;
  private final NewCityFoundColumn found;

  @Getter private final NewCityOpenColumn openColumn;

  /**
   * @param maps generates the maps to choose from
   * @param initialLevel the preselected difficulty
   * @param actions what the buttons of the panel do
   * @param browser opens the manual
   */
  public NewCityPanel(
      boolean showCancelOption,
      int initialLevel,
      Supplier<NewMap> maps,
      NewCityActions actions,
      Browser browser) {
    super(new BorderLayout(Spacing.length(COLUMN_GAP), 0));
    this.showCancelOption = showCancelOption;
    this.onLeave = actions.onLeave();
    setBorder(Spacing.border(MARGIN, MARGIN, MARGIN, MARGIN));

    found = new NewCityFoundColumn(initialLevel, maps);
    openColumn = new NewCityOpenColumn(showCancelOption, found.getFoundButton(), actions, browser);
    JPanel opening = new JPanel(new BorderLayout(Spacing.length(COLUMN_GAP), 0));
    opening.add(new JSeparator(SwingConstants.VERTICAL), BorderLayout.LINE_START);
    opening.add(openColumn.getColumn(), BorderLayout.CENTER);
    add(found.getColumn(), BorderLayout.LINE_START);
    add(opening, BorderLayout.CENTER);
    bindEscape();
  }

  /** Selects the given difficulty, for example after the player changed it in the settings. */
  public void showDifficulty(int level) {
    found.showDifficulty(level);
  }

  NewMap getShownMap() {
    return found.getShownMap();
  }

  JButton getFoundButton() {
    return found.getFoundButton();
  }

  private void bindEscape() {
    getInputMap(WHEN_IN_FOCUSED_WINDOW)
        .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), DISMISS_ACTION);
    getActionMap()
        .put(
            DISMISS_ACTION,
            new AbstractAction() {
              @Override
              public void actionPerformed(ActionEvent evt) {
                dismiss();
              }
            });
  }

  /**
   * The safe way out of a stray key press: cancels, or at the first start, where there is no city
   * to return to, founds the city on the shown map.
   */
  private void dismiss() {
    if (showCancelOption) {
      onLeave.run();
    } else {
      found.found();
    }
  }

  /** The close button of the window: does the same as Esc, so it never quits the game. */
  public void close() {
    dismiss();
  }
}
