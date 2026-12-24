package micropolisj.gameplay.view;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Turns values of the overlays into the numbered levels of the query, four for each measure: 1-4
 * density, 5-8 land value, 9-12 crime and 13-16 pollution. Whatever rates a value of these overlays
 * asks here, so that the same value always has the same level.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ZoneRatings {
  /** The values of an overlay that one level of density, crime or pollution spans. */
  private static final int LEVEL_WIDTH = 64;

  private static final int LEVELS = 4;

  private static final int FIRST_CRIME = 9;
  private static final int FIRST_POLLUTION = 13;

  /** The land values below which land is a slum, lower class and middle class. */
  private static final int SLUM_BELOW = 30;

  private static final int LOWER_CLASS_BELOW = 80;

  private static final int MIDDLE_CLASS_BELOW = 150;

  private static final int SLUM = 5;
  private static final int LOWER_CLASS = 6;
  private static final int MIDDLE_CLASS = 7;
  private static final int HIGH_VALUE = 8;

  public static int ofPopulationDensity(int value) {
    return value / LEVEL_WIDTH % LEVELS + 1;
  }

  public static int ofLandValue(int value) {
    if (value < SLUM_BELOW) {
      return SLUM;
    }
    if (value < LOWER_CLASS_BELOW) {
      return LOWER_CLASS;
    }
    return value < MIDDLE_CLASS_BELOW ? MIDDLE_CLASS : HIGH_VALUE;
  }

  public static int ofCrime(int value) {
    return value / LEVEL_WIDTH % LEVELS + FIRST_CRIME;
  }

  /** The original never tells of no pollution at all, so the lowest rating is its second level. */
  public static int ofPollution(int value) {
    return Math.max(FIRST_POLLUTION, value / LEVEL_WIDTH % LEVELS + FIRST_POLLUTION - 1) + 1;
  }
}
