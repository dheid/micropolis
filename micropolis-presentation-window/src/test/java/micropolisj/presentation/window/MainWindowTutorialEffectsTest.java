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
import micropolisj.gameplay.City;
import micropolisj.presentation.client.setting.EffectQuality;
import micropolisj.presentation.client.setting.FakePreferenceStore;
import micropolisj.presentation.client.setting.GameOptions;
import micropolisj.presentation.client.setting.MapLight;
import micropolisj.presentation.client.setting.UserSettings;
import micropolisj.presentation.compose.map.CityMapState;
import micropolisj.presentation.compose.window.GameWindowParts;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The effects of the map in the main window while the player plays the tutorial. */
class MainWindowTutorialEffectsTest {
  private final FakeGameWindow window = new FakeGameWindow();
  private final UserSettings settings = new UserSettings(new FakePreferenceStore());
  private GameOptions stored;

  @BeforeEach
  void build() throws InterruptedException, InvocationTargetException {
    settings.setOptions(
        MapLight.DAY
            .appliedTo(settings.getOptions().withQuality(EffectQuality.OFF))
            .withReducedMotion(/* reducedMotion= */ true));
    stored = settings.getOptions();
    EventQueue.invokeAndWait(
        () -> new MainWindow(window, settings, 1, () -> new City(new Random(1)), status -> {}));
  }

  @AfterEach
  void minimize() throws InterruptedException, InvocationTargetException {
    EventQueue.invokeAndWait(() -> window.getEvents().minimizedChanged(true));
  }

  private CityMapState map() {
    return window.getParts().getMap().getState();
  }

  @Test
  void showsAllEffectsOnTheMap() throws InterruptedException, InvocationTargetException {
    startTheTutorial(window);

    assertThat(map().getSmog()).isTrue();
  }

  @Test
  void stillStopsWhatMoves() throws InterruptedException, InvocationTargetException {
    startTheTutorial(window);

    assertThat(map().getDrivingCars()).isFalse();
  }

  @Test
  void showsThePlayersEffectsAfterTheLesson()
      throws InterruptedException, InvocationTargetException {
    GameWindowParts parts = startTheTutorial(window);

    EventQueue.invokeAndWait(parts.getTutorial()::stop);

    assertThat(map().getSmog()).isFalse();
  }

  @Test
  void leavesTheStoredSettingsAlone() throws InterruptedException, InvocationTargetException {
    GameWindowParts parts = startTheTutorial(window);

    EventQueue.invokeAndWait(parts.getTutorial()::stop);

    assertThat(settings.getOptions()).isEqualTo(stored);
  }
}
