package micropolisj.presentation.client.maplook.effect;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.setting.MapEffect;
import org.junit.jupiter.api.Test;

/** The map may tell that it has no GPU before the window tells which effects the player wants. */
class MapEffectsGpuFirstTest {
  private final FakeEffectScreen screen = new FakeEffectScreen();
  private final MapEffects effects = new MapEffects(screen);

  @Test
  void tellsTheScreenNothingBeforeTheOptionsCame() {
    effects.showGpu(/* gpu= */ false);

    assertThat(screen.getEffectCalls()).isZero();
  }

  @Test
  void leavesOutTheEffectsWhenTheOptionsComeAfterwards() {
    effects.showGpu(/* gpu= */ false);
    effects.showOptions(Set.of(MapEffect.SMOG), /* reducedMotion= */ false, GameMode.MODERN);

    assertThat(screen.getShown()).containsEntry(MapEffect.SMOG, false);
  }
}
