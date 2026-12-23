// This file is part of MicropolisJ.
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.window;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;

import java.awt.EventQueue;
import java.lang.reflect.InvocationTargetException;
import java.util.Collection;
import micropolisj.presentation.client.menu.MenuCommand;
import micropolisj.presentation.client.menu.MenuEntry;
import micropolisj.presentation.client.menu.MenuGroup;
import micropolisj.presentation.compose.window.GameWindowParts;

/** Starts the tutorial as the player does, with Help → Tutorial. */
final class TutorialMenu {
  private TutorialMenu() {}

  static GameWindowParts startTheTutorial(FakeGameWindow window)
      throws InterruptedException, InvocationTargetException {
    GameWindowParts parts = window.getParts();
    EventQueue.invokeAndWait(
        () -> choose(parts.getMenu().menus(), STRINGS.getString("menu.help.tutorial")));
    return parts;
  }

  private static void choose(Collection<? extends MenuEntry> entries, String label) {
    for (MenuEntry entry : entries) {
      if (entry instanceof MenuCommand command && command.label().equals(label)) {
        command.action().run();
      } else if (entry instanceof MenuGroup group) {
        choose(group.entries(), label);
      }
    }
  }
}
