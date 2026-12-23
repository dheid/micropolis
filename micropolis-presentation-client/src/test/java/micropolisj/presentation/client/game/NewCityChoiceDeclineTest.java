// This file is part of MicropolisJ.
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.game;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.Optional;
import micropolisj.presentation.client.sample.SampleCity;
import micropolisj.presentation.client.tutorial.lesson.GettingStartedLesson;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Playing another city at the first start instead of the tutorial. */
class NewCityChoiceDeclineTest {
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
  void foundingACityAtTheFirstStartDeclinesTheTutorial() {
    window.open(/* firstStart= */ true).play(window.getCity(), "Lakeview");

    assertThat(isNew()).isFalse();
  }

  @Test
  void openingACityAtTheFirstStartDeclinesTheTutorial() {
    window.getPrompts().setSampleToOpen(Optional.of(SampleCity.RADIAL));

    window.open(/* firstStart= */ true).loadSample();

    assertThat(isNew()).isFalse();
  }

  @Test
  void openingNoCityDeclinesNothing() {
    window.open(/* firstStart= */ true).loadSample();

    assertThat(isNew()).isTrue();
  }

  @Test
  void foundingACityFromARunningGameDeclinesNothing() {
    window.open(/* firstStart= */ false).play(window.getCity(), "Lakeview");

    assertThat(isNew()).isTrue();
  }
}
