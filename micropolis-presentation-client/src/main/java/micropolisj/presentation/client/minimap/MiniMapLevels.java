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

  // worse is orange and better is blue, which color blind players tell apart too
  private static final int MUCH_WORSE = 0xffd9660a; // dark orange
  private static final int WORSE = 0xffffc27a; // pale orange
  private static final int BETTER = 0xff8ab8ff; // pale blue
  private static final int MUCH_BETTER = 0xff1746b8; // dark blue

  // from the largest fall to the largest rise since the year turned
  static final List<Integer> CHANGES = List.of(MUCH_WORSE, WORSE, BETTER, MUCH_BETTER);

  // where a rise is bad, as crime and pollution: the falls are blue, the rises orange
  static final List<Integer> CHANGES_RISE_BAD = List.of(MUCH_BETTER, BETTER, WORSE, MUCH_WORSE);

  // changes of the year up to this size are noise, larger ones than the second are strong
  private static final int LARGEST_UNSHOWN_CHANGE = 5;
  private static final int LARGEST_WEAK_CHANGE = 24;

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

  /** The color of a change since the year turned, positive if for the better, or {@link #NONE}. */
  static int change(int improvement) {
    if (Math.abs(improvement) <= LARGEST_UNSHOWN_CHANGE) {
      return NONE;
    }
    if (improvement > 0) {
      return improvement > LARGEST_WEAK_CHANGE ? MUCH_BETTER : BETTER;
    }
    return improvement < -LARGEST_WEAK_CHANGE ? MUCH_WORSE : WORSE;
  }
}
