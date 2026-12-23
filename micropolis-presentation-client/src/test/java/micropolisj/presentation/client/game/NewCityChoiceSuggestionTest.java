// This file is part of MicropolisJ.
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.game;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import micropolisj.presentation.client.tutorial.lesson.GettingStartedLesson;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** When the "new city" window suggests the tutorial. */
class NewCityChoiceSuggestionTest {
  @TempDir private Path dir;

  private TutorialWindow window;

  @BeforeEach
  void open() {
    window = new TutorialWindow(dir);
  }

  @Test
  void suggestsTheTutorialAtTheFirstStart() {
    assertThat(window.open(/* firstStart= */ true).isTutorialSuggested()).isTrue();
  }

  @Test
  void suggestsNoTutorialFromARunningGame() {
    assertThat(window.open(/* firstStart= */ false).isTutorialSuggested()).isFalse();
  }

  @Test
  void suggestsNoTutorialToAPlayerWithARecentCity() {
    window.getSettings().addRecentCity("town.cty");

    assertThat(window.open(/* firstStart= */ true).isTutorialSuggested()).isFalse();
  }

  @Test
  void suggestsNoTutorialOnceItIsDeclined() {
    window.getSettings().getLessons().rememberDeclined(GettingStartedLesson.KEY);

    assertThat(window.open(/* firstStart= */ true).isTutorialSuggested()).isFalse();
  }

  @Test
  void suggestsNoTutorialOnceItIsFinished() {
    window.getSettings().getLessons().rememberFinished(GettingStartedLesson.KEY);

    assertThat(window.open(/* firstStart= */ true).isTutorialSuggested()).isFalse();
  }
}
