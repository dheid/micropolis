package micropolisj.presentation.client.minimap;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * The frame of the view on the small map glides from its old to its new place, quickly at first and
 * then more slowly.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class FrameGlide {
  /** How long the frame glides. */
  public static final int GLIDE_MILLIS = 150;

  private static final float EASE_POWER = 3f;

  /** The frame {@code sinceMillis} after it started to glide from {@code from} to {@code to}. */
  public static ViewFrame between(ViewFrame from, ViewFrame to, long sinceMillis) {
    if (sinceMillis >= GLIDE_MILLIS) {
      return to;
    }
    double done = Math.max(sinceMillis, 0L) / (double) GLIDE_MILLIS;
    double share = 1 - Math.pow(1 - done, EASE_POWER);
    return new ViewFrame(
        mixed(from.x(), to.x(), share),
        mixed(from.y(), to.y(), share),
        mixed(from.width(), to.width(), share),
        mixed(from.height(), to.height(), share));
  }

  private static double mixed(double from, double to, double share) {
    return from + (to - from) * share;
  }
}
