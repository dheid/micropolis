// This file is part of MicropolisJ.
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.window;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;
import static micropolisj.presentation.window.TutorialMenu.startTheLesson;
import static org.assertj.core.api.Assertions.assertThat;

import java.awt.EventQueue;
import java.lang.reflect.InvocationTargetException;
import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.menu.MenuCommand;
import micropolisj.presentation.client.menu.MenuGroup;
import micropolisj.presentation.client.setting.FakePreferenceStore;
import micropolisj.presentation.client.setting.UserSettings;
import micropolisj.presentation.compose.window.GameWindowParts;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Choosing one of the lessons in the menu of the main window. */
class MainWindowLessonChoiceTest {
  private final FakeGameWindow window = new FakeGameWindow();
  private final UserSettings settings = new UserSettings(new FakePreferenceStore());

  @BeforeEach
  void build() throws InterruptedException, InvocationTargetException {
    settings.getLessons().rememberFinished("tutorial.getting_started");
    EventQueue.invokeAndWait(
        () -> new MainWindow(window, settings, 1, () -> new City(new Random(1)), status -> {}));
  }

  @AfterEach
  void minimize() throws InterruptedException, InvocationTargetException {
    EventQueue.invokeAndWait(() -> window.getEvents().minimizedChanged(true));
  }

  @Test
  void startsTheChosenLesson() throws InterruptedException, InvocationTargetException {
    GameWindowParts parts = startTheLesson(window, "tutorial.money.title");

    assertThat(parts.getTutorial().getStep())
        .map(step -> step.step().titleKey())
        .contains("tutorial.money.budget.title");
  }

  @Test
  void marksALessonFinishedEarlierInItsMenu() {
    String mark = "✓ " + STRINGS.getString("tutorial.getting_started.title") + " (Finished)";

    assertThat(window.getParts().getMenu().menus())
        .flatExtracting(MenuGroup::entries)
        .filteredOn(MenuGroup.class::isInstance)
        .flatExtracting(entry -> ((MenuGroup) entry).entries())
        .extracting(entry -> entry instanceof MenuCommand command ? command.label() : "")
        .contains(mark);
  }
}
