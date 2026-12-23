// This file is part of MicropolisJ.
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.tutorial;

import static micropolisj.presentation.client.tutorial.EffectsInALesson.PLAIN;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.presentation.client.setting.EffectPresets;
import micropolisj.presentation.client.setting.EffectQuality;
import micropolisj.presentation.client.setting.MapLight;
import org.junit.jupiter.api.Test;

/** The effects and the light of the map while a lesson runs. */
class LessonEffectsTest {
  private final EffectsInALesson lesson = new EffectsInALesson();
  private final Tutorial tutorial = lesson.getTutorial();

  @Test
  void showsThePlayersEffectsWithoutALesson() {
    assertThat(lesson.shown()).isEqualTo(PLAIN);
  }

  @Test
  void showsAllEffectsDuringALesson() {
    lesson.start();

    assertThat(lesson.shown().effectsOn()).containsAll(EffectPresets.effects(EffectQuality.HIGH));
  }

  @Test
  void showsTheLightOfTheTimeOfDayDuringALesson() {
    lesson.start();

    assertThat(MapLight.chosenIn(lesson.shown())).isEqualTo(MapLight.TIME_OF_DAY);
  }

  @Test
  void tellsWhenTheLessonStartsAndEnds() {
    lesson.start();

    tutorial.stop();

    assertThat(lesson.getChanges()).hasSize(2);
  }
}
