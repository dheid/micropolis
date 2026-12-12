// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gui;

import java.awt.Window;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.function.Supplier;
import javax.swing.JDialog;
import micropolisj.engine.Micropolis;

/** Window around the {@link NewCityPanel}: start a new city or load a saved one. */
final class NewCityDialog extends JDialog {

  NewCityDialog(
      Window owner,
      boolean showCancelOption,
      UserSettings settings,
      Supplier<Micropolis> cities,
      CityFiles files) {
    super(owner);
    setTitle(GuiStrings.STRINGS.getString("welcome.caption"));
    setModal(true);

    NewCityChoice choice =
        new NewCityChoice(settings, files, new SwingUserPrompts(this), this::dispose);
    NewCityPanel panel =
        new NewCityPanel(
            showCancelOption,
            settings.options().difficulty(),
            cities,
            choice::play,
            choice::load,
            showCancelOption ? this::dispose : () -> System.exit(0));
    getContentPane().add(panel);
    getRootPane().setDefaultButton(panel.getPlayButton());

    pack();
    setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
    setLocationRelativeTo(owner);
    addWindowListener(
        new WindowAdapter() {
          @Override
          public void windowOpened(WindowEvent evt) {
            panel.getPlayButton().requestFocusInWindow();
          }

          @Override
          public void windowClosing(WindowEvent evt) {
            panel.dismiss();
          }
        });
  }
}
