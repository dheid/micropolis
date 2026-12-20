package micropolisj.presentation.client.minimap;

import java.util.List;

/** The colors of the values on the small map, as ARGB; {@link #NONE} where nothing is shown. */
final class MiniMapLevels {
  /** No color: the alpha byte of every real color is set. */
  static final int NONE = 0;

  // apart by lightness too, so that they can be read without seeing the hues (AGENTS.md 6.4)
  private static final int LOW = 0xfffff2a8; // pale yellow
  private static final int MEDIUM = 0xffff9e1f; // orange
  private static final int HIGH = 0xffd7261e; // red
  private static final int VERY_HIGH = 0xff67000d; // dark red
  private static final int PLUS = 0xff5fc25f; // green
  private static final int VERY_PLUS = 0xffd9ffd0; // pale green
  private static final int MINUS = 0xffd7641e; // burnt orange
  private static final int VERY_MINUS = 0xff67000d; // dark red

  /** The colors of the values from low to high, as the legend shows them. */
  static final List<Integer> LEVELS = List.of(LOW, MEDIUM, HIGH, VERY_HIGH);

  /** The colors of the rates of growth from falling to rising, as the legend shows them. */
  static final List<Integer> GROWTHS = List.of(VERY_MINUS, MINUS, PLUS, VERY_PLUS);

  // the values from which the next color is shown
  private static final int LOW_FROM = 50;
  private static final int MEDIUM_FROM = 100;
  private static final int HIGH_FROM = 150;
  private static final int VERY_HIGH_FROM = 200;
  // rates of growth beyond these, in either direction, are shown
  private static final int GROWTH_FROM = 20;
  private static final int STRONG_GROWTH_FROM = 100;

  private MiniMapLevels() {}

  /** The color of a value of the city, {@link #NONE} if it is too low to be shown. */
  static int level(int value) {
    if (value < LOW_FROM) {
      return NONE;
    } else if (value < MEDIUM_FROM) {
      return LOW;
    } else if (value < HIGH_FROM) {
      return MEDIUM;
    } else if (value < VERY_HIGH_FROM) {
      return HIGH;
    }
    return VERY_HIGH;
  }

  /** The color of a rate of growth, {@link #NONE} if it is weak. */
  static int growth(int rate) {
    if (rate > STRONG_GROWTH_FROM) {
      return VERY_PLUS;
    } else if (rate > GROWTH_FROM) {
      return PLUS;
    } else if (rate < -STRONG_GROWTH_FROM) {
      return VERY_MINUS;
    } else if (rate < -GROWTH_FROM) {
      return MINUS;
    }
    return NONE;
  }
}
