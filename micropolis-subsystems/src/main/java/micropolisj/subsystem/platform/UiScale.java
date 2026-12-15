package micropolisj.subsystem.platform;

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

  /** The sizes that can be chosen, on every system. */
  public static List<Integer> choices() {
    return SIZES;
  }

  /**
   * The part of a size Java2D enlarges by. It stays whole, so that the map and its tiles stay
   * sharp, and Java on Linux cuts other factors down anyway.
   */
  static int wholeFactor(int percent) {
    return percent / UNSCALED;
  }

  /** What the look and feel adds to text and controls on top of the {@link #wholeFactor}. */
  static float zoomOnTopOfWholeFactor(int percent) {
    return (float) percent / (wholeFactor(percent) * UNSCALED);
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
