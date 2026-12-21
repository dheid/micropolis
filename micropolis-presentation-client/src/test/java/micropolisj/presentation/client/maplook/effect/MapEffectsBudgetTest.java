package micropolisj.presentation.client.maplook.effect;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.setting.EffectQuality;
import micropolisj.presentation.client.setting.MapEffect;
import org.junit.jupiter.api.Test;

class MapEffectsBudgetTest {
  private final FakeEffectScreen screen = new FakeEffectScreen();
  private final MapEffects effects = new MapEffects(screen);

  MapEffectsBudgetTest() {
    effects.showOptions(
        Set.of(MapEffect.SMOG, MapEffect.NIGHT_LOOK), /* reducedMotion= */ false, GameMode.MODERN);
  }

  @Test
  void showsAnEffectWithAGpuAtFirst() {
    assertThat(screen.getShown()).containsEntry(MapEffect.SMOG, true);
  }

  @Test
  void leavesOutAPresetEffectWithoutAGpu() {
    effects.showGpu(/* gpu= */ false);

    assertThat(screen.getShown()).containsEntry(MapEffect.SMOG, false);
  }

  @Test
  void keepsTheNightLookWithoutAGpu() {
    effects.showGpu(/* gpu= */ false);

    assertThat(screen.getShown()).containsEntry(MapEffect.NIGHT_LOOK, true);
  }

  @Test
  void showsThePresetEffectAgainWhenAGpuComesBack() {
    effects.showGpu(/* gpu= */ false);
    effects.showGpu(/* gpu= */ true);

    assertThat(screen.getShown()).containsEntry(MapEffect.SMOG, true);
  }

  @Test
  void measuresNoFramesInTheClassicMode() {
    effects.showOptions(Set.of(MapEffect.WILDLIFE), /* reducedMotion= */ false, GameMode.CLASSIC);
    List<EffectQuality> steppedDownTo = new ArrayList<>();
    effects.setStepDownListener(steppedDownTo::add);
    FrameRuns.sampleOf(effects, 30);

    assertThat(steppedDownTo).isEmpty();
  }

  @Test
  void measuresNoFramesWhileSavingBattery() {
    effects.showOptions(Set.of(MapEffect.SMOG), /* reducedMotion= */ false, GameMode.MODERN);
    effects.showBatterySaving(/* saving= */ true);
    List<EffectQuality> steppedDownTo = new ArrayList<>();
    effects.setStepDownListener(steppedDownTo::add);
    FrameRuns.sampleOf(effects, 30);

    assertThat(steppedDownTo).isEmpty();
  }
}
