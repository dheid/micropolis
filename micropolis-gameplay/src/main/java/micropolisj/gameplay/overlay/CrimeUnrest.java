package micropolisj.gameplay.overlay;

/** The crime that the unemployment of a city adds to every place (rule UNEMPLOYMENT_CRIME). */
final class CrimeUnrest {

  private static final int MAX_RATING = 255;

  // at most 31, about a quarter of the base of 128 of the crime of a place
  private static final int UNEMPLOYMENT_PER_CRIME = 8;

  private CrimeUnrest() {}

  /** The crime added by an unemployment rating (0-255, negative when jobs exceed residents). */
  static int forRating(int unemploymentRating) {
    return Math.max(0, Math.min(MAX_RATING, unemploymentRating)) / UNEMPLOYMENT_PER_CRIME;
  }
}
