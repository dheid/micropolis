package micropolisj.gameplay.setting;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * A deviation of the modern mode from the rules of the original, each a switch of its own. The city
 * file stores the bit of each rule that is on, so a bit is never used again for another rule, and
 * at most 64 rules fit.
 */
@RequiredArgsConstructor
public enum CityRule {
  /** Roads and rails that a power line crosses decay like the others and leave the line (#438). */
  DECAYING_POWER_CROSSINGS(0);

  @Getter private final int bit;
}
