package micropolisj.presentation.client.maplook;

/** How dense the haze over a polluted place is drawn. */
public final class SmogShades {
  /** Below this pollution the air looks clean. */
  private static final int VISIBLE_FROM = 40;

  private static final int WORST = 255;

  /** The alpha over the worst air; the haze never hides what lies under it. */
  private static final int MAX_ALPHA = 96;

  private SmogShades() {}

  /** The alpha of the haze over a place with this {@code pollution}. */
  public static int alphaOf(int pollution) {
    if (pollution < VISIBLE_FROM) {
      return 0;
    }
    return Math.min(pollution, WORST) * MAX_ALPHA / WORST;
  }
}
