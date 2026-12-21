package micropolisj.presentation.client.setting;

import static com.google.common.base.Preconditions.checkState;

/**
 * How much of the map effects of the modern mode the player wants: none, the ones that need no
 * frame loop of their own, all of them, or the single switches as the player set them. The first
 * three are presets ({@link EffectPresets}) and also the levels the game steps down through.
 */
public enum EffectQuality {
  OFF,
  LOW,
  HIGH,
  CUSTOM;

  /** The next lower level; the lowest stays. Only a preset steps down. */
  public EffectQuality stepDown() {
    checkState(this != CUSTOM, "A custom choice has no level to step down from");
    return this == HIGH ? LOW : OFF;
  }

  /** The lower of this level and the other one; both must be presets. */
  public EffectQuality orLower(EffectQuality other) {
    checkState(this != CUSTOM && other != CUSTOM, "A custom choice has no level to compare");
    return compareTo(other) <= 0 ? this : other;
  }
}
