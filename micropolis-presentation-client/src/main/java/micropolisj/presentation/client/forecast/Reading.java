package micropolisj.presentation.client.forecast;

/**
 * The values of one city that a forecast compares, or how much those of two cities differ.
 *
 * @param around the averages near the place of the tool
 * @param city the averages of the whole city
 */
record Reading(int population, int funds, int unpoweredZones, Levels around, Levels city) {

  static final Reading NOTHING = new Reading(0, 0, 0, new Levels(0, 0, 0), new Levels(0, 0, 0));

  Reading minus(Reading other) {
    return new Reading(
        population - other.population,
        funds - other.funds,
        unpoweredZones - other.unpoweredZones,
        around.minus(other.around),
        city.minus(other.city));
  }
}
