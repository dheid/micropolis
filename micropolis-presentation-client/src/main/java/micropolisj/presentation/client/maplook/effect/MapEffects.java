package micropolisj.presentation.client.maplook.effect;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.setting.MapEffect;
import org.jspecify.annotations.Nullable;

/**
 * Hands the effects of the map to a screen: whatever the player switched on, as far as the facts
 * ({@link EffectGate}) allow it. Each fact comes in by itself and every change shows what changed;
 * call it on the user interface thread only.
 */
@RequiredArgsConstructor
public final class MapEffects {
  private final EffectScreen screen;
  private final Map<MapEffect, Boolean> shown = new EnumMap<>(MapEffect.class);
  private Set<MapEffect> switchedOn = EnumSet.noneOf(MapEffect.class);
  private EffectGate gate =
      new EffectGate(
          /* modern= */ false,
          // the map leaves out a shader itself where it draws without a GPU
          /* gpu= */ true,
          /* reducedMotion= */ false,
          /* gameRunning= */ true,
          /* windowVisible= */ true,
          /* batterySaving= */ false);
  private @Nullable Boolean moving;
  private @Nullable Boolean watched;

  /** The switches of the player, whether motion is reduced and the mode of the city. */
  public void showOptions(Set<MapEffect> on, boolean reducedMotion, GameMode mode) {
    switchedOn = EnumSet.noneOf(MapEffect.class);
    switchedOn.addAll(on);
    gate = gate.withReducedMotion(reducedMotion).withModern(mode == GameMode.MODERN);
    update();
  }

  /** Whether the game runs and the window is in sight. */
  public void showWatching(boolean gameRunning, boolean windowVisible) {
    gate = gate.withGameRunning(gameRunning).withWindowVisible(windowVisible);
    update();
  }

  /** Whether the game saves battery. */
  public void showBatterySaving(boolean saving) {
    gate = gate.withBatterySaving(saving);
    update();
  }

  private void update() {
    for (MapEffect effect : MapEffect.values()) {
      boolean now = gate.shows(effect, switchedOn.contains(effect));
      if (!Boolean.valueOf(now).equals(shown.put(effect, now))) {
        screen.show(effect, now);
      }
    }
    boolean nowMoving = gate.movesThings();
    if (!Boolean.valueOf(nowMoving).equals(moving)) {
      moving = nowMoving;
      screen.showMotion(nowMoving);
    }
    boolean nowWatched = gate.gameRunning() && gate.windowVisible();
    if (!Boolean.valueOf(nowWatched).equals(watched)) {
      watched = nowWatched;
      screen.showWatched(nowWatched);
    }
  }
}
