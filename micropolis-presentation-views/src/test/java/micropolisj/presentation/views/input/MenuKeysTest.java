// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.views.input;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;
import static org.assertj.core.api.Assertions.assertThat;

import javax.swing.JMenuItem;
import javax.swing.KeyStroke;
import org.junit.jupiter.api.Test;

class MenuKeysTest {
  private static final String NEW_CITY = "menu.game.new";

  @Test
  void givesTheItemTheMnemonicOfTheBundle() {
    JMenuItem item = new JMenuItem();

    MenuKeys.apply(item, NEW_CITY);

    assertThat(item.getMnemonic())
        .isEqualTo(KeyStroke.getKeyStroke(STRINGS.getString(NEW_CITY + ".key")).getKeyCode());
  }

  @Test
  void givesTheItemTheShortcutOfTheBundle() {
    JMenuItem item = new JMenuItem();

    MenuKeys.apply(item, NEW_CITY);

    assertThat(item.getAccelerator())
        .isEqualTo(KeyStroke.getKeyStroke(STRINGS.getString(NEW_CITY + ".shortcut")));
  }

  @Test
  void leavesAnItemWithoutKeysAlone() {
    JMenuItem item = new JMenuItem();

    MenuKeys.apply(item, "no.such.menu");

    assertThat(item.getAccelerator()).isNull();
  }
}
