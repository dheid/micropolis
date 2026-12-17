// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.window;

import static micropolisj.presentation.compose.SettingsDialogKt.settingsDialog;
import static micropolisj.subsystem.platform.InterfaceLook.zoomFactor;

import java.awt.Dimension;
import java.awt.Rectangle;
import java.awt.Window;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.function.Supplier;
import javax.swing.JDialog;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.game.NewCityChoice;
import micropolisj.presentation.client.newcity.GeneratedMaps;
import micropolisj.presentation.client.newcity.NewCityActions;
import micropolisj.presentation.client.persistence.CityFiles;
import micropolisj.presentation.client.setting.LastCity;
import micropolisj.presentation.client.setting.SettingsActions;
import micropolisj.presentation.client.setting.UserSettings;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.presentation.views.dialog.NewCityPanel;
import micropolisj.presentation.views.dialog.ScreenFittingPane;
import micropolisj.subsystem.platform.DesktopBrowser;

/** Window around the {@link NewCityPanel}: start a new city or load a saved one. */
final class NewCityDialog extends JDialog {

  /** Height kept free for the title bar, which the system draws at its own size. */
  private static final int TITLE_BAR = 48;

  private final NewCityPanel panel;

  NewCityDialog(
      Window owner,
      boolean showCancelOption,
      UserSettings settings,
      Supplier<City> cities,
      CityFiles files,
      SettingsActions preferences) {
    super(owner);
    setTitle(GuiStrings.STRINGS.getString("welcome.caption"));
    setModal(true);

    NewCityChoice choice =
        new NewCityChoice(
            settings,
            files,
            new SwingUserPrompts(
                this,
                new ComposePromptDialog(this, GuiStrings.STRINGS, preferences::currentTheme),
                preferences::currentTheme),
            () -> ScenarioDialog.choose(this, preferences::currentTheme),
            this::dispose);
    panel =
        new NewCityPanel(
            showCancelOption,
            settings.getOptions().difficulty(),
            new GeneratedMaps(cities, choice::play),
            new NewCityActions(
                choice::load,
                choice::loadSample,
                choice::startScenario,
                () -> changeSettings(preferences, settings),
                this::dispose),
            new DesktopBrowser());
    if (!showCancelOption) {
      new LastCity(settings, files::openRecent)
          .name()
          .ifPresent(name -> panel.getOpenColumn().offerContinue(name, choice::resume));
    }
    panel.getOpenColumn().makeDefaultButtonOf(getRootPane());
    getContentPane().add(new ScreenFittingPane(panel, roomOn(owner)));

    pack();
    setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
    setLocationRelativeTo(owner);
    addWindowListener(
        new WindowAdapter() {
          @Override
          public void windowOpened(WindowEvent evt) {
            panel.getOpenColumn().focusDefaultButton();
          }

          @Override
          public void windowClosing(WindowEvent evt) {
            panel.close();
          }
        });
  }

  /** Opens the settings above this window and shows the difficulty chosen there. */
  private void changeSettings(SettingsActions preferences, UserSettings settings) {
    settingsDialog(this, preferences.currentOptions(), zoomFactor(), preferences::apply)
        .setVisible(true);
    panel.showDifficulty(settings.getOptions().difficulty());
  }

  /** The largest content the screen of the owner can show in a window. */
  private static Dimension roomOn(Window owner) {
    Rectangle screen = MainWindow.usableBounds(owner.getGraphicsConfiguration());
    return new Dimension(screen.width, screen.height - TITLE_BAR);
  }
}
