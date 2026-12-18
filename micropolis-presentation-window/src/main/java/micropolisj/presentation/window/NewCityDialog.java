// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.window;

import static micropolisj.presentation.compose.SettingsDialogKt.settingsDialog;
import static micropolisj.presentation.compose.newcity.NewCityDialogKt.showNewCityDialog;
import static micropolisj.subsystem.platform.InterfaceLook.zoomFactor;

import java.awt.Window;
import java.net.URI;
import java.util.function.Supplier;
import javax.swing.JDialog;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.game.NewCityChoice;
import micropolisj.presentation.client.newcity.GeneratedMaps;
import micropolisj.presentation.client.newcity.NewCityActions;
import micropolisj.presentation.client.newcity.NewCityChooser;
import micropolisj.presentation.client.persistence.CityFiles;
import micropolisj.presentation.client.setting.LastCity;
import micropolisj.presentation.client.setting.SettingsActions;
import micropolisj.presentation.client.setting.UserSettings;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.presentation.compose.newcity.NewCityParts;
import micropolisj.subsystem.platform.Browser;
import micropolisj.subsystem.platform.DesktopBrowser;

/**
 * Shows the "new city" dialog, start a new city or load a saved one, as composables in a modal
 * dialog until the window itself is Compose; an untested adapter like the other dialog hosts
 * (AGENTS.md 5.4a).
 */
final class NewCityDialog {

  private NewCityDialog() {}

  static void show(
      Window owner,
      boolean showCancelOption,
      UserSettings settings,
      Supplier<City> cities,
      CityFiles files,
      SettingsActions preferences) {
    showNewCityDialog(
        owner,
        preferences.currentTheme(),
        zoomFactor(),
        dialog -> parts(dialog, showCancelOption, settings, cities, files, preferences));
  }

  private static NewCityParts parts(
      JDialog dialog,
      boolean showCancelOption,
      UserSettings settings,
      Supplier<City> cities,
      CityFiles files,
      SettingsActions preferences) {
    NewCityChoice choice =
        new NewCityChoice(
            settings,
            files,
            new ComposeUserPrompts(
                dialog,
                new ComposePromptDialog(dialog, GuiStrings.STRINGS, preferences::currentTheme),
                preferences::currentTheme),
            () -> ScenarioDialog.choose(dialog, preferences::currentTheme),
            dialog::dispose);
    NewCityChooser chooser =
        new NewCityChooser(
            new GeneratedMaps(cities, choice::play),
            settings.getOptions().difficulty(),
            showCancelOption,
            dialog::dispose);
    Browser browser = new DesktopBrowser();
    String continueName =
        showCancelOption ? null : new LastCity(settings, files::openRecent).name().orElse(null);
    return new NewCityParts(
        chooser,
        showCancelOption,
        new NewCityActions(
            choice::load,
            choice::loadSample,
            choice::startScenario,
            () ->
                settingsDialog(
                        dialog, preferences.currentOptions(), zoomFactor(), preferences::apply)
                    .setVisible(true),
            dialog::dispose),
        continueName,
        choice::resume,
        address -> browser.open(URI.create(address)),
        () -> settings.getOptions().difficulty());
  }
}
