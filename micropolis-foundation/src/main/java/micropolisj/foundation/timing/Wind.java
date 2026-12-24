package micropolisj.foundation.timing;

/** The prevailing wind: it follows the month alone, so it needs no state and no random draw. */
public final class Wind {
  private static final int WEEKS_PER_MONTH = 4;
  private static final int MONTHS_PER_YEAR = 12;

  private Wind() {}

  /**
   * The direction the wind blows to in the month of the given time.
   *
   * @param cityTime the city time in weeks; a negative time counts as week 0, because the
   *     simulation never passes one
   */
  public static WindDirection blowingAt(int cityTime) {
    int month = Math.max(cityTime, 0) / WEEKS_PER_MONTH % MONTHS_PER_YEAR;
    return switch (month) {
      case 3, 4 -> WindDirection.NORTH;
      case 5, 6 -> WindDirection.WEST;
      case 7, 8 -> WindDirection.SOUTH;
      default -> WindDirection.EAST;
    };
  }
}
