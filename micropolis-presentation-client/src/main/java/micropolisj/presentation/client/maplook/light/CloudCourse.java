package micropolisj.presentation.client.maplook.light;

import lombok.Getter;
import micropolisj.foundation.timing.WindDirection;

/**
 * Where the field of clouds has drifted to. The wind changes its direction with the month, so the
 * way is added up as the clock of the clouds goes on; a new direction changes only the course,
 * never the place. The shift stays between 0 and {@link CloudDrift#PATTERN_TILES}, where the noise
 * repeats, so that coming round is not seen.
 */
public final class CloudCourse {
  // a longer way since the last frame is no step of the clock: it started again (reduced motion, a
  // map shown anew) or nobody looked for long
  private static final int LONGEST_STEP_MILLIS = 60_000;

  private int followedMillis;

  /** How far the field has moved to the right, in tiles. */
  @Getter private float shiftX;

  /** How far the field has moved down, in tiles. */
  @Getter private float shiftY;

  /**
   * Moves the field along {@code wind} by the time the clock of the clouds has gone on since the
   * last call, so the same time moves it only once. {@code millis} comes round at {@link
   * CloudDrift#PERIOD_MILLIS}.
   */
  public void follow(int millis, WindDirection wind) {
    int passed = Math.floorMod(millis - followedMillis, CloudDrift.PERIOD_MILLIS);
    followedMillis = millis;
    if (passed <= LONGEST_STEP_MILLIS) {
      float way = CloudDrift.offsetTiles(passed);
      shiftX = wrapped(shiftX + way * wind.dx());
      shiftY = wrapped(shiftY + way * wind.dy());
    }
  }

  private static float wrapped(float tiles) {
    float rest = tiles % CloudDrift.PATTERN_TILES;
    return rest < 0 ? rest + CloudDrift.PATTERN_TILES : rest;
  }
}
