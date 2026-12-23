// This file is part of MicropolisJ.
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.tutorial;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashMap;
import java.util.Map;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.maplook.effect.EffectScreen;
import micropolisj.presentation.client.maplook.effect.MapEffects;
import micropolisj.presentation.client.setting.EffectSwitch;
import micropolisj.presentation.client.setting.MapEffect;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** What protects the player and the computer still applies to the effects of a lesson. */
class LessonEffectsLimitsTest {
  private final EffectsInALesson lesson = new EffectsInALesson();
  private final Map<EffectSwitch, Boolean> shown = new HashMap<>();
  private final MapEffects map =
      new MapEffects(
          new EffectScreen() {
            @Override
            public void show(EffectSwitch effect, boolean isShown) {
              shown.put(effect, isShown);
            }

            @Override
            public void showMotion(boolean moving) {
              // the single effects tell it
            }

            @Override
            public void showWatched(boolean watched) {
              // no clock runs here
            }
          });

  @BeforeEach
  void showTheEffectsOfALesson() {
    lesson.start();
    show(/* reducedMotion= */ false);
  }

  private void show(boolean reducedMotion) {
    map.showOptions(lesson.shown().effectsOn(), reducedMotion, GameMode.MODERN);
  }

  @Test
  void reducedMotionStillStopsWhatMoves() {
    show(/* reducedMotion= */ true);

    assertThat(shown).containsEntry(MapEffect.DRIVING_CARS, false);
  }

  @Test
  void batterySavingStillWins() {
    map.showBatterySaving(/* saving= */ true);

    assertThat(shown).containsEntry(MapEffect.DRIVING_CARS, false);
  }

  @Test
  void aMissingGraphicsCardStillWins() {
    map.showGpu(/* gpu= */ false);

    assertThat(shown).containsEntry(MapEffect.SMOG, false);
  }

  @Test
  void aSlowMapStillStepsDown() {
    for (long frame = 1; frame <= 600; frame++) {
      map.showFrame(frame * 100_000_000L);
    }

    assertThat(shown).containsEntry(MapEffect.SMOG, false);
  }
}
