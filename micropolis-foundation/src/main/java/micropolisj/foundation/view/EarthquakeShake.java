package micropolisj.foundation.view;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * How finely an earthquake shake is divided, shared by the loop that times it and the map that
 * draws it.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class EarthquakeShake {
  /** Number of shake positions one earthquake cycles through. */
  public static final int STEPS = 40;
}
