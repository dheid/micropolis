package micropolisj.presentation.client.maplook.effect;

/** Gates for tests. */
final class EffectGates {
  private EffectGates() {}

  /** Every fact allows every effect. */
  static EffectGate allowed() {
    return new EffectGate(
        /* modern= */ true,
        /* gpu= */ true,
        /* reducedMotion= */ false,
        /* gameRunning= */ true,
        /* windowVisible= */ true,
        /* batterySaving= */ false);
  }
}
