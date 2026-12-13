package micropolisj.playtest.check;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import micropolisj.engine.CensusCounter;
import micropolisj.engine.CensusView;
import micropolisj.engine.Micropolis;

/** Invariants of the numbers of a city. */
final class CityChecks {

  private CityChecks() {}

  static List<Observation> inspect(Micropolis city) {
    List<Observation> seen = new ArrayList<>();
    int funds = city.getBudget().getTotalFunds();
    if (funds < 0) {
      seen.add(Observation.ofCity(Check.FUNDS, "NEGATIVE", "funds " + funds));
    }
    CensusView census = city.getCensus();
    negativePopulation(
            city.getCityPopulation(),
            census.get(CensusCounter.RESIDENTIAL_POPULATION),
            census.get(CensusCounter.COMMERCIAL_POPULATION),
            census.get(CensusCounter.INDUSTRIAL_POPULATION))
        .ifPresent(seen::add);
    return seen;
  }

  static Optional<Observation> negativePopulation(int... populations) {
    for (int population : populations) {
      if (population < 0) {
        return Optional.of(
            Observation.ofCity(Check.POPULATION, "NEGATIVE", "population " + population));
      }
    }
    return Optional.empty();
  }
}
