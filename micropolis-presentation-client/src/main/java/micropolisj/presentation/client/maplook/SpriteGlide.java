package micropolisj.presentation.client.maplook;

import static com.google.common.base.Preconditions.checkArgument;

/**
 * Where a sprite is between two steps of the simulation, so that the modern mode can let it glide
 * instead of jump. A sprite that moves farther than {@link #JUMP_UNITS} in one step, because the
 * game placed it anew or wrapped it, is not drawn across the map but at its new position.
 */
public final class SpriteGlide {
  /** Two tiles in sprite units: a larger step is a jump, not a glide. */
  public static final int JUMP_UNITS = 32;

  private static final int FULL_STEP_PERMILLE = 1000;

  private SpriteGlide() {}

  /**
   * The coordinate {@code permille} thousandths of the way from {@code last} to {@code current}.
   */
  public static int between(int last, int current, int permille) {
    checkArgument(
        permille >= 0 && permille <= FULL_STEP_PERMILLE,
        "permille must be between 0 and %s, but was %s",
        FULL_STEP_PERMILLE,
        permille);
    if (Math.abs(current - last) > JUMP_UNITS) {
      return current;
    }
    return last + (current - last) * permille / FULL_STEP_PERMILLE;
  }
}
