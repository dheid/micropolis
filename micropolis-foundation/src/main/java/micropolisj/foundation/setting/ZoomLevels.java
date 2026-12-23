package micropolisj.foundation.setting;

/** The tile sizes the map can be displayed in. */
public final class ZoomLevels {
  private static final int[] LEVELS = {8, 12, 16, 24, 32, 48, 64, 96};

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

  /**
   * Returns the next zoom level in pixels for {@code direction} (positive zooms in, negative zooms
   * out), clamped to the smallest and largest levels. Sizes between levels move to the next level
   * in the requested direction.
   */
  public static int next(int currentSize, int direction) {
    int[] levels = LEVELS;
    if (direction > 0) {
      for (int level : levels) {
        if (level > currentSize) {
          return level;
        }
      }
      return levels[levels.length - 1];
    }
    for (int i = levels.length - 1; i >= 0; i--) {
      if (levels[i] < currentSize) {
        return levels[i];
      }
    }
    return levels[0];
  }
}
