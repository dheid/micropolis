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
import micropolisj.engine.City;
import micropolisj.gui.dialog.GeneratedMaps;
import micropolisj.gui.dialog.NewCityActions;
import micropolisj.gui.dialog.NewCityPanel;
import micropolisj.gui.dialog.ScenarioDialog;
import micropolisj.gui.setting.LastCity;
import micropolisj.gui.setting.UserSettings;
import micropolisj.presentation.client.text.GuiStrings;

/** Window around the {@link NewCityPanel}: start a new city or load a saved one. */
final class NewCityDialog extends JDialog {

  NewCityDialog(
      Window owner,
      boolean showCancelOption,
      UserSettings settings,
      Supplier<City> cities,
      CityFiles files,
      Runnable quit) {
    super(owner);
    setTitle(GuiStrings.STRINGS.getString("welcome.caption"));
    setModal(true);

    NewCityChoice choice =
        new NewCityChoice(
            settings,
            files,
            new SwingUserPrompts(this),
            () -> ScenarioDialog.choose(this),
            this::dispose);
    NewCityPanel panel =
        new NewCityPanel(
            showCancelOption,
            settings.getOptions().difficulty(),
            new GeneratedMaps(cities, choice::play),
            new NewCityActions(
                choice::load,
                choice::loadSample,
                choice::startScenario,
                showCancelOption ? this::dispose : quit));
    getContentPane().add(panel);
    if (!showCancelOption) {
      new LastCity(settings, files::openRecent)
          .name()
          .ifPresent(name -> panel.getFooter().offerContinue(name, choice::resume));
    }
    panel.getFooter().makeDefaultButtonOf(getRootPane());

    pack();
    setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
    setLocationRelativeTo(owner);
    addWindowListener(
        new WindowAdapter() {
          @Override
          public void windowOpened(WindowEvent evt) {
            panel.getFooter().focusDefaultButton();
          }

          @Override
          public void windowClosing(WindowEvent evt) {
            panel.dismiss();
          }
        });
  }
}
