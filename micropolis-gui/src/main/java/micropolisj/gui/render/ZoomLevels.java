package micropolisj.gui.render;

/** The tile sizes the map can be displayed in. */
public final class ZoomLevels {
  private static final int[] LEVELS = {8, 12, 16, 24, 32};

  private ZoomLevels() {}

  public static int[] all() {
    return LEVELS.clone();
  }

  /** The supported size closest to the given one, e.g. for a hand-edited preference. */
  public static int nearest(int size) {
    int best = LEVELS[0];
    for (int level : LEVELS) {
      if (Math.abs((long) level - size) < Math.abs((long) best - size)) {
        best = level;
      }
    }
    return best;
  }
}
