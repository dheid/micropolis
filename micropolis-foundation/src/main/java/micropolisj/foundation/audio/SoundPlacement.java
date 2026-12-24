package micropolisj.foundation.audio;

import static com.google.common.base.Preconditions.checkArgument;

/**
 * Where a sound is heard from.
 *
 * @param pan from -1 (left) to 1 (right), 0 being the middle
 * @param level how much of the loudness is left, from 0 (silent) to 1 (near)
 * @param highs the share of the high frequencies that are left, from 0 (dull) to 1 (near)
 */
public record SoundPlacement(float pan, float level, float highs) {
  /** A sound without a place: in the middle, as loud and as bright as recorded. */
  public static final SoundPlacement CENTRED = new SoundPlacement(0, 1, 1);

  public SoundPlacement {
    checkArgument(pan >= -1 && pan <= 1, "pan %s is not from -1 to 1", pan);
    checkArgument(level >= 0 && level <= 1, "level %s is not from 0 to 1", level);
    checkArgument(highs >= 0 && highs <= 1, "highs %s is not from 0 to 1", highs);
  }
}
