package micropolisj.presentation.client.maplook.effect;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.presentation.client.setting.MapEffect;
import org.junit.jupiter.api.Test;

class EffectGateTest {
  private static final boolean ON = true;
  private static final boolean OFF = false;
  private final EffectGate allowed = EffectGates.allowed();

  @Test
  void showsAPlainEffectInTheModernModeWithItsSwitch() {
    assertThat(allowed.shows(MapEffect.SMOOTH_OVERLAYS, ON)).isTrue();
  }

  @Test
  void showsNothingInTheClassicMode() {
    assertThat(allowed.withModern(false).shows(MapEffect.SMOOTH_OVERLAYS, ON)).isFalse();
  }

  @Test
  void showsNothingWhoseSwitchIsOff() {
    assertThat(allowed.shows(MapEffect.SMOOTH_OVERLAYS, OFF)).isFalse();
  }

  @Test
  void leavesOutAShaderWithoutAGpu() {
    assertThat(allowed.withGpu(false).shows(MapEffect.GROUND_VARIATION, ON)).isFalse();
  }

  @Test
  void showsAShaderWithAGpu() {
    assertThat(allowed.shows(MapEffect.GROUND_VARIATION, ON)).isTrue();
  }

  @Test
  void showsAnEffectThatAGpuOnlyImprovesWithoutOne() {
    assertThat(allowed.withGpu(false).shows(MapEffect.SMOG, ON)).isTrue();
  }

  @Test
  void stopsAnAnimationWithReducedMotion() {
    assertThat(allowed.withReducedMotion(true).shows(MapEffect.WATER_SHIMMER, ON)).isFalse();
  }

  @Test
  void stopsAnAnimationWhileTheGameIsPaused() {
    assertThat(allowed.withGameRunning(false).shows(MapEffect.SMOOTH_SPRITES, ON)).isFalse();
  }

  @Test
  void stopsAnAnimationWhileTheWindowIsHidden() {
    assertThat(allowed.withWindowVisible(false).shows(MapEffect.DRIVING_CARS, ON)).isFalse();
  }

  @Test
  void stopsAnAnimationWhileSavingBattery() {
    assertThat(allowed.withBatterySaving(true).shows(MapEffect.CHIMNEY_SMOKE, ON)).isFalse();
  }
}
