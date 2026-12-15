package micropolisj.presentation.playtest.answer;

import micropolisj.gameplay.CensusCounter;

/** The values of a city that a forecast compares. */
public record Outlook(int funds, int population, ByZone demand, int score, int unpowered) {

  /** Reads the values of the city as it is now. */
  public static Outlook from(ReportedCity city) {
    return new Outlook(
        city.budget().getTotalFunds(),
        city.population().getAsInt(),
        CityReport.demand(city),
        city.evaluation().getCityScore(),
        city.census().get(CensusCounter.UNPOWERED_ZONE));
  }

  /** How much more or less each value is than in the other outlook. */
  Outlook minus(Outlook other) {
    return new Outlook(
        funds - other.funds,
        population - other.population,
        demand.minus(other.demand),
        score - other.score,
        unpowered - other.unpowered);
  }
}
