package micropolisj.presentation.client.maplook.effect;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.setting.MapEffect;
import org.junit.jupiter.api.Test;

class MapEffectsTest {
  private static final boolean STILL = false;
  private static final boolean REDUCED = true;
  private final FakeEffectScreen screen = new FakeEffectScreen();
  private final MapEffects effects = new MapEffects(screen);

  @Test
  void showsASwitchedOnEffectInTheModernMode() {
    effects.showOptions(Set.of(MapEffect.SMOG), STILL, GameMode.MODERN);

    assertThat(screen.getShown()).containsEntry(MapEffect.SMOG, true);
  }

  @Test
  void showsNothingInTheClassicMode() {
    effects.showOptions(Set.of(MapEffect.SMOG), STILL, GameMode.CLASSIC);

    assertThat(screen.getShown()).containsEntry(MapEffect.SMOG, false);
  }

  @Test
  void leavesAnEffectOffWhoseSwitchIsOff() {
    effects.showOptions(Set.of(MapEffect.SMOG), STILL, GameMode.MODERN);

    assertThat(screen.getShown()).containsEntry(MapEffect.GLOW, false);
  }

  @Test
  void tellsTheScreenNothingTwice() {
    effects.showOptions(Set.of(MapEffect.SMOG), STILL, GameMode.MODERN);
    int first = screen.getEffectCalls();
    effects.showOptions(Set.of(MapEffect.SMOG), STILL, GameMode.MODERN);

    assertThat(screen.getEffectCalls()).isEqualTo(first);
  }

  @Test
  void stopsAnAnimationWhenTheGamePauses() {
    effects.showOptions(Set.of(MapEffect.WATER_SHIMMER), STILL, GameMode.MODERN);
    effects.showWatching(/* gameRunning= */ false, /* windowVisible= */ true);

    assertThat(screen.getShown()).containsEntry(MapEffect.WATER_SHIMMER, false);
  }

  @Test
  void showsTheAnimationAgainWhenTheWindowComesBack() {
    effects.showOptions(Set.of(MapEffect.WATER_SHIMMER), STILL, GameMode.MODERN);
    effects.showWatching(/* gameRunning= */ true, /* windowVisible= */ false);
    effects.showWatching(/* gameRunning= */ true, /* windowVisible= */ true);

    assertThat(screen.getShown()).containsEntry(MapEffect.WATER_SHIMMER, true);
  }

  @Test
  void stopsAnAnimationWhileSavingBattery() {
    effects.showOptions(Set.of(MapEffect.DRIVING_CARS), STILL, GameMode.MODERN);
    effects.showBatterySaving(true);

    assertThat(screen.getShown()).containsEntry(MapEffect.DRIVING_CARS, false);
  }

  @Test
  void keepsAStillEffectWhileSavingBattery() {
    effects.showOptions(Set.of(MapEffect.SMOG), STILL, GameMode.MODERN);
    effects.showBatterySaving(true);

    assertThat(screen.getShown()).containsEntry(MapEffect.SMOG, true);
  }

  @Test
  void letsThingsMoveInTheModernMode() {
    effects.showOptions(Set.of(), STILL, GameMode.MODERN);

    assertThat(screen.isMoving()).isTrue();
  }

  @Test
  void stopsThingsWithReducedMotion() {
    effects.showOptions(Set.of(), REDUCED, GameMode.MODERN);

    assertThat(screen.isMoving()).isFalse();
  }
}
