package micropolisj.presentation.client.maplook.effect;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.setting.MapEffect;
import org.junit.jupiter.api.Test;

/** What changes slowly on its own, as the light of the day, is told whether someone watches. */
class MapEffectsWatchedTest {
  private final FakeEffectScreen screen = new FakeEffectScreen();
  private final MapEffects effects = new MapEffects(screen);

  @Test
  void theScreenLearnsAtTheStartThatTheMapIsWatched() {
    effects.showOptions(Set.of(), /* reducedMotion= */ false, GameMode.MODERN);

    assertThat(screen.getWatchedCalls()).isEqualTo(1);
  }

  @Test
  void theMapIsNotWatchedWhileTheGamePauses() {
    effects.showWatching(/* gameRunning= */ false, /* windowVisible= */ true);

    assertThat(screen.isWatched()).isFalse();
  }

  @Test
  void theMapIsNotWatchedWhileTheWindowIsOutOfSight() {
    effects.showWatching(/* gameRunning= */ true, /* windowVisible= */ false);

    assertThat(screen.isWatched()).isFalse();
  }

  @Test
  void theMapIsWatchedAgainWhenTheGameRunsInSight() {
    effects.showWatching(/* gameRunning= */ false, /* windowVisible= */ false);
    effects.showWatching(/* gameRunning= */ true, /* windowVisible= */ true);

    assertThat(screen.isWatched()).isTrue();
  }

  @Test
  void savingBatteryDoesNotStopWatching() {
    effects.showBatterySaving(/* saving= */ true);

    assertThat(screen.isWatched()).isTrue();
  }

  @Test
  void reducedMotionDoesNotStopWatching() {
    effects.showOptions(Set.of(MapEffect.DAY_LIGHT), /* reducedMotion= */ true, GameMode.MODERN);

    assertThat(screen.isWatched()).isTrue();
  }

  @Test
  void theScreenIsToldOnlyWhenWatchingChanges() {
    effects.showWatching(/* gameRunning= */ false, /* windowVisible= */ true);
    effects.showWatching(/* gameRunning= */ false, /* windowVisible= */ false);

    assertThat(screen.getWatchedCalls()).isEqualTo(1);
  }
}
