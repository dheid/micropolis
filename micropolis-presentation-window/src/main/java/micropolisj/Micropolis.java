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
import micropolisj.gameplay.City;
import micropolisj.presentation.client.setting.UserSettings;
import micropolisj.presentation.window.MainWindow;
import micropolisj.subsystem.platform.DisplayScaling;
import micropolisj.subsystem.platform.InterfaceLook;
import micropolisj.subsystem.platform.SwingTexts;

final class Micropolis {
  private Micropolis() {}

  private static void createAndShowGui(UserSettings settings, float zoom) {
    settings.applyLanguage();
    InterfaceLook.install(settings.getOptions().theme());
    InterfaceLook.zoom(zoom);
    SwingTexts.install(Locale.getDefault());
    MainWindow win = new MainWindow(settings, () -> new City(new Random()), System::exit);
    win.setVisible(true);
    win.start();
  }

  public static void main(String[] args) {
    UserSettings settings = UserSettings.load();
    float zoom = DisplayScaling.system().apply(settings.getOptions().uiScale());
    SwingUtilities.invokeLater(() -> createAndShowGui(settings, zoom));
  }
}
