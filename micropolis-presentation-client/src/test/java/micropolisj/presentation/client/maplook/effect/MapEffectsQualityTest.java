package micropolisj.presentation.client.maplook.effect;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.setting.EffectQuality;
import micropolisj.presentation.client.setting.EffectSwitch;
import micropolisj.presentation.client.setting.MapEffect;
import org.junit.jupiter.api.Test;

class MapEffectsQualityTest {
  private static final boolean STILL = false;
  private static final Set<EffectSwitch> ANIMATED_AND_STILL =
      Set.of(MapEffect.WILDLIFE, MapEffect.SMOG, MapEffect.NIGHT_LOOK);
  private final FakeEffectScreen screen = new FakeEffectScreen();
  private final MapEffects effects = new MapEffects(screen);
  private final List<EffectQuality> steppedDownTo = new ArrayList<>();

  MapEffectsQualityTest() {
    effects.setStepDownListener(steppedDownTo::add);
    effects.showOptions(ANIMATED_AND_STILL, STILL, GameMode.MODERN);
  }

  @Test
  void stopsAnEffectWithALoopAfterSlowFrames() {
    FrameRuns.sampleOf(effects, 30);

    assertThat(screen.getShown()).containsEntry(MapEffect.WILDLIFE, false);
  }

  @Test
  void keepsAnEffectWithoutALoopAfterSlowFrames() {
    FrameRuns.sampleOf(effects, 30);

    assertThat(screen.getShown()).containsEntry(MapEffect.SMOG, true);
  }

  @Test
  void keepsAnEffectWithALoopAfterTheSlowFramesOfAFilm() {
    effects.setMeasuringFrames(false);
    FrameRuns.sampleOf(effects, 30);

    assertThat(screen.getShown()).containsEntry(MapEffect.WILDLIFE, true);
  }

  @Test
  void keepsAnEffectWithALoopAfterQuickFrames() {
    FrameRuns.sampleOf(effects, 10);

    assertThat(screen.getShown()).containsEntry(MapEffect.WILDLIFE, true);
  }

  @Test
  void tellsTheListenerTheLevelItSteppedDownTo() {
    FrameRuns.sampleOf(effects, 30);

    assertThat(steppedDownTo).containsExactly(EffectQuality.LOW);
  }

  @Test
  void tellsTheListenerNothingAfterQuickFrames() {
    FrameRuns.sampleOf(effects, 10);

    assertThat(steppedDownTo).isEmpty();
  }

  @Test
  void tellsTheListenerNothingWhenNothingThePlayerSwitchedOnIsLost() {
    effects.showOptions(Set.of(MapEffect.SMOG), STILL, GameMode.MODERN);
    FrameRuns.sampleOf(effects, 30);

    assertThat(steppedDownTo).isEmpty();
  }

  @Test
  void keepsTheLowerLevelWhenFramesGetQuick() {
    FrameRuns.sampleOf(effects, 30);
    FrameRuns.sampleOf(effects, 10);

    assertThat(screen.getShown()).containsEntry(MapEffect.WILDLIFE, false);
  }

  @Test
  void bringsTheEffectBackWhenThePlayerChooses() {
    FrameRuns.sampleOf(effects, 30);
    effects.showEffectsChosen();

    assertThat(screen.getShown()).containsEntry(MapEffect.WILDLIFE, true);
  }
}
