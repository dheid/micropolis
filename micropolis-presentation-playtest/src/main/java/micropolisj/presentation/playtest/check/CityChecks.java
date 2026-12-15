package micropolisj.presentation.playtest.check;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CensusView;

/** Invariants of the numbers of a city. */
final class CityChecks {

  private CityChecks() {}

  static List<Observation> inspect(InspectedCity city) {
    List<Observation> seen = new ArrayList<>();
    int funds = city.budget().getTotalFunds();
    if (funds < 0) {
      seen.add(Observation.ofCity(Check.FUNDS, "NEGATIVE", "funds " + funds));
    }
    CensusView census = city.census();
    negativePopulation(
            city.population().getAsInt(),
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
