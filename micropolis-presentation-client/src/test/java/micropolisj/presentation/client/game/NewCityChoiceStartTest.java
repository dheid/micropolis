// This file is part of MicropolisJ.
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.game;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import micropolisj.presentation.client.setting.UserSettings;
import micropolisj.presentation.client.tutorial.GettingStartedLesson;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Starting the tutorial in the "new city" window. */
class NewCityChoiceStartTest {
  @TempDir private Path dir;

  private TutorialWindow window;

  @BeforeEach
  void open() {
    window = new TutorialWindow(dir);
  }

  private boolean isNew() {
    return window.getSettings().getLessons().isNew(GettingStartedLesson.KEY);
  }

  @Test
  void startingTheTutorialRunsIt() {
    window.open(/* firstStart= */ true).startTutorial();

    assertThat(window.getTutorial().getStep()).isPresent();
  }

  @Test
  void startingTheTutorialClosesTheWindow() {
    window.open(/* firstStart= */ true).startTutorial();

    assertThat(window.getClosed()).hasSize(1);
  }

  @Test
  void startingTheTutorialDeclinesNothing() {
    window.open(/* firstStart= */ true).startTutorial();

    assertThat(isNew()).isTrue();
  }

  @Test
  void startingTheTutorialLeavesTheHintsOnForTheNewPlayer() {
    window.open(/* firstStart= */ true).startTutorial();
    window.getSettings().addRecentCity("tutorial.cty");
    window.getSettings().store();

    assertThat(new UserSettings(window.getStore()).getOptions().hints()).isTrue();
  }

  @Test
  void startingTheTutorialKeepsTheDifficulty() {
    window.getSettings().rememberDifficulty(2);

    window.open(/* firstStart= */ true).startTutorial();

    assertThat(window.getSettings().getOptions().difficulty()).isEqualTo(2);
  }
}
