// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gui;

import static micropolisj.gui.MainWindow.EXTENSION;

import java.awt.event.KeyEvent;
import java.io.File;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.util.ResourceBundle;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.KeyStroke;
import javax.swing.WindowConstants;
import javax.swing.filechooser.FileNameExtensionFilter;
import micropolisj.engine.Micropolis;

/** Window around the {@link NewCityPanel}: start a new city or load a saved one. */
public class NewCityDialog extends JDialog {
  private static final Logger LOG = System.getLogger(NewCityDialog.class.getName());

  private static final ResourceBundle strings = MainWindow.strings;

  public NewCityDialog(MainWindow owner, boolean showCancelOption) {
    super(owner);
    setTitle(strings.getString("welcome.caption"));
    setModal(true);

    assert owner != null;

    NewCityPanel panel =
        new NewCityPanel(
            showCancelOption,
            owner.preferredDifficulty(),
            owner.cities(),
            engine -> {
              owner.rememberDifficulty(engine.getGameLevel());
              startPlaying(engine, null);
            },
            this::onLoadCityClicked,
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

  private void onLoadCityClicked() {
    try {
      JFileChooser fc = new JFileChooser();
      FileNameExtensionFilter filter1 =
          new FileNameExtensionFilter(strings.getString("cty_file"), EXTENSION);
      fc.setFileFilter(filter1);

      int rv = fc.showOpenDialog(this);
      if (rv == JFileChooser.APPROVE_OPTION) {
        File file = fc.getSelectedFile();
        Micropolis newEngine = ((MainWindow) getOwner()).cities().get();
        newEngine.load(file);
        startPlaying(newEngine, file);
      }
    } catch (Exception e) {
      LOG.log(Level.ERROR, "onLoadCityClicked failed", e);
      JOptionPane.showMessageDialog(
          this, e, strings.getString("main.error_caption"), JOptionPane.ERROR_MESSAGE);
    }
  }

  private void startPlaying(Micropolis newEngine, File file) {
    MainWindow win = (MainWindow) getOwner();
    win.setEngine(newEngine);
    win.setCurrentFile(file);
    win.makeClean();
    if (file != null) {
      win.addRecentCity(file);
    }
    dispose();
  }
}
