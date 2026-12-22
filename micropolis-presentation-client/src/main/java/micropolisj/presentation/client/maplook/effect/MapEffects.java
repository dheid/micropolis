package micropolisj.presentation.client.maplook.effect;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.setting.EffectPresets;
import micropolisj.presentation.client.setting.EffectQuality;
import micropolisj.presentation.client.setting.MapEffect;
import org.jspecify.annotations.Nullable;

/**
 * Hands the effects of the map to a screen: whatever the player switched on, as far as the facts
 * ({@link EffectGate}) and the budget of the computer ({@link EffectBudget}) allow it. Each fact
 * comes in by itself and every change shows what changed; call it on the user interface thread
 * only. The frames it is told about ({@link #showFrame}) measure the speed of the computer: when
 * they are slow it steps the quality down by itself, for good until the player chooses again.
 */
@RequiredArgsConstructor
public final class MapEffects {
  private final EffectScreen screen;
  private final Map<MapEffect, Boolean> shown = new EnumMap<>(MapEffect.class);
  private final EffectBudget budget = new EffectBudget();
  private final FrameMeter frames = new FrameMeter(this::showFrameAverage);

  /** Hears the level the quality stepped down to, when that takes away an effect that is on. */
  @Setter private Consumer<EffectQuality> stepDownListener = quality -> {};

  /**
   * Whether the frames measure the speed of the computer. A film switches it off, because it draws
   * each frame for as long as it takes and its frames are apart as the film says, not as the
   * computer manages.
   */
  @Setter private boolean measuringFrames = true;

  private Set<MapEffect> switchedOn = EnumSet.noneOf(MapEffect.class);
  private boolean isOptionsShown;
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
    isOptionsShown = true;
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
    budget.setBatterySaving(saving);
    gate = gate.withBatterySaving(saving);
    update();
  }

  /** Whether a graphics card draws the map. */
  public void showGpu(boolean gpu) {
    EffectQuality before = budget.ceiling();
    budget.setGpu(gpu);
    // before the options came there is nothing to show, and the screen keeps what it has
    if (isOptionsShown && budget.ceiling() != before) {
      update();
    }
  }

  /**
   * A frame of the map was drawn at this time of the frame clock, in nanoseconds. Only a map that
   * shows effects counts, and not while the game saves battery, which draws fewer frames on
   * purpose.
   */
  public void showFrame(long nanos) {
    if (measuringFrames && gate.modern() && !gate.batterySaving()) {
      frames.frameAt(nanos);
    }
  }

  /** The next frame of the map does not follow the last one directly: it sleeps in between. */
  public void showRest() {
    frames.rest();
  }

  /** The player chose in the settings, so that the quality steps up again as far as it may. */
  public void showEffectsChosen() {
    budget.reset();
    update();
  }

  private void showFrameAverage(double millis) {
    EffectQuality before = budget.ceiling();
    budget.showFrameAverage(millis);
    EffectQuality after = budget.ceiling();
    if (after == before) {
      return;
    }
    update();
    if (switchedOn.stream()
        .anyMatch(effect ->
            EffectPresets.allows(before, effect) && !EffectPresets.allows(after, effect))) {
      stepDownListener.accept(after);
    }
  }

  private void update() {
    for (MapEffect effect : MapEffect.values()) {
      boolean now = gate.shows(effect, isWithinBudget(effect));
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

  // on by the player and not above what the computer can afford
  private boolean isWithinBudget(MapEffect effect) {
    return switchedOn.contains(effect) && EffectPresets.allows(budget.ceiling(), effect);
  }
}
