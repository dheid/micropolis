package micropolisj.gui.platform;

import java.util.List;

/** The sizes, in percent, the whole user interface can be displayed in. */
public final class UiScale {
  /** Follow the screen or the desktop setting. */
  public static final int AUTOMATIC = 0;

  private static final List<Integer> SIZES = List.of(AUTOMATIC, 100, 125, 150, 175, 200, 250, 300);
  private static final int UNSCALED = 100;
  private static final int MAXIMUM = 300;
  private static final int REFERENCE_DPI = 96;
  // every window has to fit into this many scaled pixels
  private static final int MIN_WIDTH = 1280;
  private static final int MIN_HEIGHT = 800;

  private UiScale() {}

  /**
   * The sizes that can be chosen on a system. Java on Linux cuts scales down to whole factors, and
   * on macOS it cannot be told a scale at all.
   */
  public static List<Integer> choices(String osName) {
    if (osName.startsWith("Mac")) {
      return List.of(AUTOMATIC);
    }
    if (osName.startsWith("Linux")) {
      return SIZES.stream().filter(size -> size % UNSCALED == 0).toList();
    }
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

  /** The automatic scale for a screen of the given size in pixels. */
  static int forScreen(int width, int height) {
    int factor = Math.min(width / MIN_WIDTH, height / MIN_HEIGHT);
    return Math.clamp((long) factor * UNSCALED, UNSCALED, MAXIMUM);
  }

  /** The automatic scale for the font resolution the desktop asks for. */
  static int forDpi(int dpi) {
    int factor = Math.round((float) dpi / REFERENCE_DPI);
    return Math.clamp((long) factor * UNSCALED, UNSCALED, MAXIMUM);
  }
}
