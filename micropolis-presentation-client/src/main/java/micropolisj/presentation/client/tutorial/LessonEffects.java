// This file is part of MicropolisJ.
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.tutorial;

import com.google.common.collect.Sets;
import java.util.Set;
import java.util.function.Supplier;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.setting.EffectPresets;
import micropolisj.presentation.client.setting.EffectQuality;
import micropolisj.presentation.client.setting.EffectSwitch;
import micropolisj.presentation.client.setting.GameOptions;
import micropolisj.presentation.client.setting.MapEffect;
import micropolisj.presentation.client.setting.MapLight;
import org.jspecify.annotations.Nullable;

/**
 * The effects and the light the map shows: during a lesson all effects of the modern mode and the
 * light of the time of day, whatever the player has set. Nothing of this is stored, and what
 * protects the player and the computer still applies to it. Once the player changes the effects or
 * the light during the lesson, that choice counts.
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class LessonEffects {
  private static final Set<EffectSwitch> LIGHTS = Set.of(MapEffect.NIGHT_LOOK, MapEffect.DAY_LIGHT);

  private final Tutorial tutorial;
  private final Supplier<GameOptions> options;
  private final Runnable changed;

  // the options of the player when the running lesson started, null while none runs
  private @Nullable GameOptions atStart;
  private boolean effectsTakenOver;
  private boolean lightTakenOver;

  /**
   * Follows the lessons of {@code tutorial} and calls {@code changed} when one starts or ends.
   *
   * @param options the options of the player as they are stored
   */
  public static LessonEffects follow(
      Tutorial tutorial, Supplier<GameOptions> options, Runnable changed) {
    LessonEffects effects = new LessonEffects(tutorial, options, changed);
    tutorial.subscribe(effects::lessonChanged);
    return effects;
  }

  /** The options of the player with the effects and the light that the map shows now. */
  public GameOptions shownIn(GameOptions stored) {
    if (atStart == null) {
      return stored;
    }
    effectsTakenOver |= !besidesLights(stored).equals(besidesLights(atStart));
    lightTakenOver |= MapLight.chosenIn(stored) != MapLight.chosenIn(atStart);
    GameOptions shown =
        effectsTakenOver
            ? stored
            : stored.withEffects(EffectPresets.applying(EffectQuality.HIGH, stored.effectsOn()));
    return lightTakenOver ? shown : MapLight.TIME_OF_DAY.appliedTo(shown);
  }

  /** The player chose a light, which may be the stored one that the lesson does not show. */
  public void lightChosen() {
    lightTakenOver = true;
  }

  private void lessonChanged() {
    boolean running = tutorial.getStep().isPresent();
    if (running != (atStart != null)) {
      atStart = running ? options.get() : null;
      effectsTakenOver = false;
      lightTakenOver = false;
      changed.run();
    }
  }

  private static Set<EffectSwitch> besidesLights(GameOptions options) {
    return Set.copyOf(Sets.difference(options.effectsOn(), LIGHTS));
  }
}
