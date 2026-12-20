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
import micropolisj.gameplay.City;
import micropolisj.presentation.client.game.DisplayRequirement;
import micropolisj.presentation.client.newcity.NewCities;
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
  private Micropolis() {}

  public static void main(String[] args) {
    IntegratedGraphics.prefer(System.getProperties());
    PlayerFolder.ensureExists(System.getProperties());
    new DisplayRequirement(GraphicsEnvironment.isHeadless(), GuiStrings.STRINGS)
        .exitUnlessMet(System::exit);
    UserSettings settings = new UserSettings(JavaPreferenceStore.ofPlayer());
    float zoom = DisplayScaling.system().apply(settings.getOptions().uiScale());
    settings.applyLanguage();
    AppIcon.installTaskbarIcon();
    NewCities cities =
        new NewCities(() -> new City(new Random()), () -> settings.getOptions().newCityMode());
    GameApplication.run(
        settings.getOptions().theme(),
        zoom,
        application -> new MainWindow(application, settings, zoom, cities, System::exit));
  }
}
