// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.views.dialog;

import static micropolisj.presentation.views.dialog.NewCityPanelTest.find;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import javax.swing.DefaultButtonModel;
import javax.swing.JRadioButton;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameLevel;
import micropolisj.presentation.client.newcity.NewCityActions;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.subsystem.render.OverlayMapView;
import micropolisj.testing.CityPanels;
import org.junit.jupiter.api.Test;

/** Keyboard and screen reader structure of the difficulty choice and the map preview. */
class NewCityPanelAccessibilityTest {

  @Test
  void difficultyButtonsShareOneButtonGroup() {
    NewCityPanel panel =
        new NewCityPanel(
            /* showCancelOption= */ true,
            GameLevel.MIN_LEVEL,
            CityPanels.generatedMaps(() -> new City(new Random(1)), city -> {}),
            new NewCityActions(() -> {}, () -> {}, () -> {}, () -> {}, () -> {}),
            address -> true);

    assertThat(
            find(panel, JRadioButton.class).stream()
                .map(b -> ((DefaultButtonModel) b.getModel()).getGroup())
                .distinct()
                .toList())
        .singleElement()
        .isNotNull();
  }

  @Test
  void difficultyGroupIsNamedForScreenReaders() {
    NewCityPanel panel =
        new NewCityPanel(
            /* showCancelOption= */ true,
            GameLevel.MIN_LEVEL,
            CityPanels.generatedMaps(() -> new City(new Random(1)), city -> {}),
            new NewCityActions(() -> {}, () -> {}, () -> {}, () -> {}, () -> {}),
            address -> true);

    assertThat(
            find(panel, JRadioButton.class)
                .get(0)
                .getParent()
                .getAccessibleContext()
                .getAccessibleName())
        .isEqualTo(GuiStrings.STRINGS.getString("menu.difficulty"));
  }

  @Test
  void mapPreviewHasAnAccessibleName() {
    NewCityPanel panel =
        new NewCityPanel(
            /* showCancelOption= */ true,
            GameLevel.MIN_LEVEL,
            CityPanels.generatedMaps(() -> new City(new Random(1)), city -> {}),
            new NewCityActions(() -> {}, () -> {}, () -> {}, () -> {}, () -> {}),
            address -> true);

    assertThat(find(panel, OverlayMapView.class).get(0).getAccessibleContext().getAccessibleName())
        .isEqualTo(GuiStrings.STRINGS.getString("welcome.map_preview"));
  }
}
