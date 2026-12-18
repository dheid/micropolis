// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj;

import java.awt.EventQueue;
import java.awt.GraphicsEnvironment;
import java.util.Random;
import java.util.prefs.Preferences;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.game.DisplayRequirement;
import micropolisj.presentation.client.setting.UserSettings;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.presentation.window.JavaPreferenceStore;
import micropolisj.presentation.window.MainWindow;
import micropolisj.subsystem.platform.AppIcon;
import micropolisj.subsystem.platform.DisplayScaling;

/** Entry point of the game: shows the main window with a new city. */
public final class Micropolis {
  /**
   * Where the settings of players are stored. It is the node of the package the settings class
   * lived in until 2.3.0; a fixed path keeps existing settings when the class moves.
   */
  private static final String PREFERENCES_NODE = "/micropolisj/gui";

  private Micropolis() {}

  private static void createAndShowGui(UserSettings settings, float zoom) {
    settings.applyLanguage();
    AppIcon.installTaskbarIcon();
    new MainWindow(settings, zoom, () -> new City(new Random()), System::exit).start();
  }

  public static void main(String[] args) {
    new DisplayRequirement(GraphicsEnvironment.isHeadless(), GuiStrings.STRINGS)
        .exitUnlessMet(System::exit);
    UserSettings settings =
        new UserSettings(new JavaPreferenceStore(Preferences.userRoot().node(PREFERENCES_NODE)));
    float zoom = DisplayScaling.system().apply(settings.getOptions().uiScale());
    EventQueue.invokeLater(() -> createAndShowGui(settings, zoom));
  }
}
