// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gui;

import java.awt.Window;
import java.awt.event.KeyEvent;
import java.util.Optional;
import java.util.function.Supplier;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.KeyStroke;
import javax.swing.WindowConstants;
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
    setTitle(MainWindow.strings.getString("welcome.caption"));
    setModal(true);

    UserPrompts prompts = new SwingUserPrompts(this);
    NewCityPanel panel =
        new NewCityPanel(
            showCancelOption,
            settings.options().difficulty(),
            cities,
            city -> {
              settings.rememberDifficulty(city.getGameLevel());
              files.started(city, Optional.empty());
              dispose();
            },
            () -> {
              if (files.openChosen(prompts)) {
                dispose();
              }
            },
            showCancelOption ? this::dispose : () -> System.exit(0));
    getContentPane().add(panel);
    getRootPane().setDefaultButton(panel.getPlayButton());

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
