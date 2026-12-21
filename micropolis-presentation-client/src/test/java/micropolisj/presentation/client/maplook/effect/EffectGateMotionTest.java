package micropolisj.presentation.client.maplook.effect;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class EffectGateMotionTest {
  private final EffectGate allowed = EffectGates.allowed();

  @Test
  void letsThingsMoveWhenNothingStopsThem() {
    assertThat(allowed.movesThings()).isTrue();
  }

  @Test
  void stopsTheMotionInTheClassicMode() {
    assertThat(allowed.withModern(false).movesThings()).isFalse();
  }

  @Test
  void stopsTheMotionWithReducedMotion() {
    assertThat(allowed.withReducedMotion(true).movesThings()).isFalse();
  }

  @Test
  void stopsTheMotionWhileTheGameIsPaused() {
    assertThat(allowed.withGameRunning(false).movesThings()).isFalse();
  }

  @Test
  void stopsTheMotionWhileTheWindowIsHidden() {
    assertThat(allowed.withWindowVisible(false).movesThings()).isFalse();
  }

  @Test
  void stopsTheMotionWhileSavingBattery() {
    assertThat(allowed.withBatterySaving(true).movesThings()).isFalse();
  }
}
