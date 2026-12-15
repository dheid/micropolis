package micropolisj.gameplay.persistence;

/**
 * Replaces values of a loaded city that the simulation can never produce, because city files are
 * untrusted. The parts of the city check the values they own themselves when they are restored.
 */
final class RecordSanitizer {
  /** The highest city class, a megalopolis; the lowest, 0, is a village. */
  private static final int MAX_CITY_CLASS = 5;

  private static final int VILLAGE = 0;
  private static final int MIN_CITY_SCORE = 1;
  private static final int MAX_CITY_SCORE = 999;

  /** The score of a newly founded city. */
  private static final int NEUTRAL_CITY_SCORE = 500;

  private RecordSanitizer() {}

  static CityRecord sanitize(CityRecord city) {
    return city.withCityTime(Math.max(0, city.cityTime()))
        .withCityClass(cityClass(city.cityClass()))
        .withCityScore(cityScore(city.cityScore()))
        .withCrimeRamp(Math.max(0, city.crimeRamp()))
        .withPolluteRamp(Math.max(0, city.polluteRamp()))
        .withLandValueAverage(Math.max(0, city.landValueAverage()))
        .withCrimeAverage(Math.max(0, city.crimeAverage()))
        .withPollutionAverage(Math.max(0, city.pollutionAverage()));
  }

  private static int cityClass(int loaded) {
    return loaded < VILLAGE || loaded > MAX_CITY_CLASS ? VILLAGE : loaded;
  }

  private static int cityScore(int loaded) {
    return loaded < MIN_CITY_SCORE || loaded > MAX_CITY_SCORE ? NEUTRAL_CITY_SCORE : loaded;
  }
}
