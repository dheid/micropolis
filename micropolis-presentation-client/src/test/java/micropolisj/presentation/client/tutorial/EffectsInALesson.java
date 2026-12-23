// This file is part of MicropolisJ.
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.tutorial;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import micropolisj.presentation.client.setting.EffectQuality;
import micropolisj.presentation.client.setting.GameOptions;
import micropolisj.presentation.client.setting.MapLight;

/** A player who switched off what can be switched off and may play a lesson. */
@Getter
final class EffectsInALesson {
  static final GameOptions PLAIN =
      MapLight.DAY.appliedTo(GameOptions.defaults().withQuality(EffectQuality.OFF));

  private final LessonTown town = new LessonTown();
  private final Tutorial tutorial = town.getTutorial();
  private final List<String> changes = new ArrayList<>();
  @Setter private GameOptions stored = PLAIN;
  private final LessonEffects effects =
      LessonEffects.follow(tutorial, () -> stored, () -> changes.add("changed"));

  void start() {
    town.start(SampleLesson.WHOLE);
  }

  GameOptions shown() {
    return effects.shownIn(stored);
  }
}
