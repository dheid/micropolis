// This file is part of MicropolisJ.
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.window;

import static micropolisj.presentation.window.TutorialMenu.startTheTutorial;
import static org.assertj.core.api.Assertions.assertThat;

import java.awt.EventQueue;
import java.lang.reflect.InvocationTargetException;
import java.util.Random;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.map.MapView;
import micropolisj.presentation.client.setting.FakePreferenceStore;
import micropolisj.presentation.client.setting.UserSettings;
import micropolisj.presentation.client.tutorial.lesson.GettingStartedLesson;
import micropolisj.presentation.client.tutorial.lesson.LessonCatalog;
import micropolisj.presentation.compose.window.GameWindowParts;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The tutorial as the player starts it from the menu of the main window. */
class MainWindowTutorialStartTest {
  private final FakeGameWindow window = new FakeGameWindow();
  private final UserSettings settings = new UserSettings(new FakePreferenceStore());

  @BeforeEach
  void build() throws InterruptedException, InvocationTargetException {
    EventQueue.invokeAndWait(
        () -> new MainWindow(window, settings, 1, () -> new City(new Random(1)), status -> {}));
  }

  @AfterEach
  void minimize() throws InterruptedException, InvocationTargetException {
    EventQueue.invokeAndWait(() -> window.getEvents().minimizedChanged(true));
  }

  @Test
  void runsTheLesson() throws InterruptedException, InvocationTargetException {
    assertThat(startTheTutorial(window).getTutorial().getStep()).isPresent();
  }

  @Test
  void centersTheMapOnceItHasASize() throws InterruptedException, InvocationTargetException {
    MapView view = startTheTutorial(window).getMap().getState().getView();

    EventQueue.invokeAndWait(() -> view.resize(320, 240));

    CityLocation start = LessonCatalog.ALL.getFirst().startPlace().get();
    assertThat(view.tileAt(160, 120)).isEqualTo(start);
  }

  @Test
  void remembersThatThePlayerEndedTheLesson()
      throws InterruptedException, InvocationTargetException {
    GameWindowParts parts = startTheTutorial(window);

    EventQueue.invokeAndWait(parts.getTutorial()::stop);

    assertThat(settings.getLessons().isNew(GettingStartedLesson.KEY)).isFalse();
  }
}
