package micropolisj.presentation.client.maplook.effect;

import lombok.Setter;
import micropolisj.presentation.client.setting.EffectQuality;

/**
 * What the computer can afford of the map effects: the highest quality the game allows now, the
 * ceiling. Without a GPU it is {@code OFF}, while the battery saver is on {@code LOW}, otherwise
 * {@code HIGH}, and each sample of frames that took too long ({@link #SLOW_FRAME_MILLIS}) lowers it
 * by one more level. A slow computer does not get faster by itself, so the ceiling does not rise
 * again when frames get quick: only {@link #reset} (the player chose) or a restart does that, and
 * the look does not flip back and forth. Call it on the user interface thread only.
 */
public final class EffectBudget {
  /**
   * An average above this many milliseconds a frame is slow, which is less than 40 frames a second.
   */
  public static final double SLOW_FRAME_MILLIS = 25;

  /** Whether a graphics card draws the map. */
  @Setter private boolean gpu = true;

  /** Whether the game saves battery. */
  @Setter private boolean batterySaving;

  private int stepsDown;

  /** The average time of a sample of frames; a slow one steps the ceiling down one level. */
  public void showFrameAverage(double millis) {
    if (millis > SLOW_FRAME_MILLIS) {
      stepsDown++;
    }
  }

  /** Forgets the steps down, so that the effects come back as far as the facts allow. */
  public void reset() {
    stepsDown = 0;
  }

  /** The highest quality that the facts and the speed of the frames allow now. */
  public EffectQuality ceiling() {
    EffectQuality ceiling = factsCeiling();
    for (int step = 0; step < stepsDown; step++) {
      ceiling = ceiling.stepDown();
    }
    return ceiling;
  }

  private EffectQuality factsCeiling() {
    if (!gpu) {
      return EffectQuality.OFF;
    }
    return batterySaving ? EffectQuality.LOW : EffectQuality.HIGH;
  }
}
