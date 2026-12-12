package micropolisj.playtest;

import java.util.ArrayList;
import java.util.List;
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
    int lowest =
        Math.min(
            city.getCityPopulation(),
            Math.min(city.getResPop(), Math.min(city.getComPop(), city.getIndPop())));
    if (lowest < 0) {
      seen.add(Observation.ofCity(Check.POPULATION, "NEGATIVE", "population " + lowest));
    }
    return seen;
  }
}
