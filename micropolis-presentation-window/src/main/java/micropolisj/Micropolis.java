// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj;

import java.awt.GraphicsEnvironment;
import java.util.Random;
import java.util.prefs.Preferences;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.game.DisplayRequirement;
import micropolisj.presentation.client.persistence.PlayerFolder;
import micropolisj.presentation.client.setting.UserSettings;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.presentation.compose.window.GameApplication;
import micropolisj.presentation.window.JavaPreferenceStore;
import micropolisj.presentation.window.MainWindow;
import micropolisj.subsystem.platform.AppIcon;
import micropolisj.subsystem.platform.DisplayScaling;
import micropolisj.subsystem.platform.IntegratedGraphics;

/** Entry point of the game: runs the Compose application with the main window until it closes. */
public final class Micropolis {
  /**
   * Where the settings of players are stored. It is the node of the package the settings class
   * lived in until 2.3.0; a fixed path keeps existing settings when the class moves.
   */
  private static final String PREFERENCES_NODE = "/micropolisj/gui";

  private Micropolis() {}

  public static void main(String[] args) {
    IntegratedGraphics.prefer(System.getProperties());
    PlayerFolder.ensureExists(System.getProperties());
    new DisplayRequirement(GraphicsEnvironment.isHeadless(), GuiStrings.STRINGS)
        .exitUnlessMet(System::exit);
    UserSettings settings =
        new UserSettings(new JavaPreferenceStore(Preferences.userRoot().node(PREFERENCES_NODE)));
    float zoom = DisplayScaling.system().apply(settings.getOptions().uiScale());
    settings.applyLanguage();
    AppIcon.installTaskbarIcon();
    GameApplication.run(
        settings.getOptions().theme(),
        zoom,
        application ->
            new MainWindow(
                application, settings, zoom, () -> new City(new Random()), System::exit));
  }
}
