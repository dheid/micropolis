// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj;

import java.util.Locale;
import java.util.Random;
import javax.swing.SwingUtilities;
import micropolisj.gui.MainWindow;
import micropolisj.gui.platform.InterfaceLook;
import micropolisj.gui.platform.SwingTexts;
import micropolisj.gui.setting.UserSettings;

class Micropolis {
  private static void createAndShowGUI(UserSettings settings, float zoom) {
    settings.applyLanguage();
    InterfaceLook.install(settings.getOptions().theme());
    InterfaceLook.zoom(zoom);
    SwingTexts.install(Locale.getDefault());
    MainWindow win =
        new MainWindow(settings, () -> new micropolisj.engine.Micropolis(new Random()));
    win.setVisible(true);
    win.doNewCity(true);
  }

  public static void main(String[] args) {
    UserSettings settings = UserSettings.load();
    float zoom = settings.applyUiScale();
    SwingUtilities.invokeLater(() -> createAndShowGUI(settings, zoom));
  }
}
