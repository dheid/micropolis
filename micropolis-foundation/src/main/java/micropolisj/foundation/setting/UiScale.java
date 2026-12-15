package micropolisj.foundation.setting;

import java.util.List;

/** The sizes, in percent, the whole user interface can be displayed in. */
public final class UiScale {
  /** Follow the screen or the desktop setting. */
  public static final int AUTOMATIC = 0;

  private static final List<Integer> SIZES = List.of(AUTOMATIC, 100, 125, 150, 175, 200, 250, 300);
  private static final int UNSCALED = 100;

  private UiScale() {}

  /** The sizes that can be chosen, on every system. */
  public static List<Integer> choices() {
    return SIZES;
  }

  /** The supported choice closest to the given one, e.g. for a hand-edited preference. */
  public static int nearest(int percent) {
    if (percent <= AUTOMATIC) {
      return AUTOMATIC;
    }
    int best = UNSCALED;
    for (int choice : SIZES) {
      if (choice != AUTOMATIC
          && Math.abs((long) choice - percent) < Math.abs((long) best - percent)) {
        best = choice;
      }
    }
    return best;
  }
}
