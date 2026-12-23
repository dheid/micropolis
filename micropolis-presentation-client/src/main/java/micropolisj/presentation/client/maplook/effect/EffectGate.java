package micropolisj.presentation.client.maplook.effect;

import lombok.With;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.setting.EffectSwitch;
import micropolisj.presentation.client.setting.GpuUse;

/** The facts that decide whether the effects of the map are shown. */
public record EffectGate(
    @With boolean modern,
    @With boolean gpu,
    @With boolean reducedMotion,
    @With boolean gameRunning,
    @With boolean windowVisible,
    @With boolean batterySaving) {

  /** Whether things that move over the map may move: the particles and the animated effects. */
  public boolean movesThings() {
    return modern && !reducedMotion && gameRunning && windowVisible && !batterySaving;
  }

  /** Whether the effect is shown, given whether the player switched it on. */
  public boolean shows(EffectSwitch effect, boolean switchedOn) {
    boolean isForModern = effect.getMode() == GameMode.MODERN;
    if (!switchedOn || modern != isForModern) {
      return false;
    }
    if (effect.getGpuUse() == GpuUse.REQUIRED && !gpu) {
      return false;
    }
    return !effect.isAnimates() || movesThings();
  }
}
