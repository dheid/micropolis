package micropolisj.presentation.client.maplook.motion.curve;

import java.util.Arrays;

/**
 * The mean of the last values, its window sliding continuously from one value to the next: at the
 * end of a step it is where it starts in the step after.
 */
final class SlidingMean {
  private static final int FULL_STEP_PERMILLE = 1000;

  /** One value more than the window, the oldest first. */
  private final int[] values;

  /** A history in which every value so far was {@code first}. */
  SlidingMean(int window, int first) {
    values = new int[window + 1];
    Arrays.fill(values, first);
  }

  void add(int value) {
    System.arraycopy(values, 1, values, 0, values.length - 1);
    values[values.length - 1] = value;
  }

  int getNewest() {
    return values[values.length - 1];
  }

  /**
   * The mean {@code permille} thousandths of the way from the window before the newest value to the
   * window with it.
   */
  float meanAt(int permille) {
    int window = values.length - 1;
    long older = 0;
    for (int i = 0; i < window; i++) {
      older += values[i];
    }
    long change = (long) values[window] - values[0];
    return (older * FULL_STEP_PERMILLE + change * permille)
        / (float) ((long) window * FULL_STEP_PERMILLE);
  }
}
