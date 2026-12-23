// This file is part of MicropolisJ.
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.tutorial;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.presentation.client.setting.EffectPresets;
import micropolisj.presentation.client.setting.EffectQuality;
import micropolisj.presentation.client.setting.MapEffect;
import micropolisj.presentation.client.setting.MapLight;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** What the player chooses during a lesson counts at once. */
class LessonEffectsChoiceTest {
  private final EffectsInALesson lesson = new EffectsInALesson();
  private final Tutorial tutorial = lesson.getTutorial();

  @BeforeEach
  void start() {
    lesson.start();
  }

  @Test
  void takesAChangeOfTheEffectsAtOnce() {
    lesson.setStored(lesson.getStored().withEffect(MapEffect.SMOG, /* on= */ true));

    assertThat(lesson.shown().effectsOn())
        .containsExactlyInAnyOrder(MapEffect.SMOG, MapEffect.DAY_LIGHT);
  }

  @Test
  void keepsTheLightOfTheLessonWhenOnlyTheEffectsChange() {
    lesson.setStored(lesson.getStored().withEffect(MapEffect.SMOG, /* on= */ true));

    assertThat(MapLight.chosenIn(lesson.shown())).isEqualTo(MapLight.TIME_OF_DAY);
  }

  @Test
  void takesAChangeOfTheLightAtOnce() {
    lesson.setStored(MapLight.NIGHT.appliedTo(lesson.getStored()));

    assertThat(MapLight.chosenIn(lesson.shown())).isEqualTo(MapLight.NIGHT);
  }

  @Test
  void keepsAllEffectsWhenOnlyTheLightChanges() {
    lesson.setStored(MapLight.NIGHT.appliedTo(lesson.getStored()));

    assertThat(lesson.shown().effectsOn()).containsAll(EffectPresets.effects(EffectQuality.HIGH));
  }

  @Test
  void takesALightChosenThatThePlayerHadBefore() {
    lesson.getEffects().lightChosen();

    assertThat(MapLight.chosenIn(lesson.shown())).isEqualTo(MapLight.DAY);
  }

  @Test
  void showsEverythingAgainInTheNextLesson() {
    lesson.getEffects().lightChosen();
    tutorial.stop();

    lesson.start();

    assertThat(MapLight.chosenIn(lesson.shown())).isEqualTo(MapLight.TIME_OF_DAY);
  }
}
