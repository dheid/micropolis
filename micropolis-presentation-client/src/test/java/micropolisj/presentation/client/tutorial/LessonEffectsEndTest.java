// This file is part of MicropolisJ.
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.tutorial;

import static micropolisj.presentation.client.tutorial.EffectsInALesson.PLAIN;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The effects of the player are back after every kind of end of a lesson. */
class LessonEffectsEndTest {
  private final EffectsInALesson lesson = new EffectsInALesson();
  private final Tutorial tutorial = lesson.getTutorial();

  @Test
  void showsThePlayersEffectsAfterTheLessonIsStopped() {
    lesson.start();

    tutorial.stop();

    assertThat(lesson.shown()).isEqualTo(PLAIN);
  }

  @Test
  void showsThePlayersEffectsAfterAnotherCityIsPlayed() {
    lesson.start();

    tutorial.cityReplaced();

    assertThat(lesson.shown()).isEqualTo(PLAIN);
  }

  @Test
  void showsThePlayersEffectsAfterTheCityLeftTheModernMode() {
    lesson.start();

    lesson.getTown().getCity().getSettings().setMode(GameMode.CLASSIC);

    assertThat(lesson.shown()).isEqualTo(PLAIN);
  }

  @Test
  void showsThePlayersEffectsAfterTheLastStep() {
    lesson.getTown().start(SampleLesson.only(SampleLesson.LOOK));

    tutorial.move(LessonMove.SKIP);
    tutorial.move(LessonMove.NEXT);

    assertThat(lesson.shown()).isEqualTo(PLAIN);
  }
}
