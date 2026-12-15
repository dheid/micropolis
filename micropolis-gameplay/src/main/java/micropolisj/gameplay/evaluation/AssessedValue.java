package micropolisj.gameplay.evaluation;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CensusView;

/** The assessed value of a city: what its roads, rails and public buildings are worth. */
final class AssessedValue {

  private AssessedValue() {}

  static int assess(CensusView census) {
    int z = 0;
    z += census.get(CensusCounter.ROAD) * 5;
    z += census.get(CensusCounter.RAIL) * 10;
    z += census.get(CensusCounter.POLICE_STATION) * 1000;
    z += census.get(CensusCounter.FIRE_STATION) * 1000;
    z += census.get(CensusCounter.HOSPITAL) * 400;
    z += census.get(CensusCounter.STADIUM) * 3000;
    z += census.get(CensusCounter.SEAPORT) * 5000;
    z += census.get(CensusCounter.AIRPORT) * 10_000;
    z += census.get(CensusCounter.COAL_PLANT) * 3000;
    z += census.get(CensusCounter.NUCLEAR_PLANT) * 6000;
    return z * 1000;
  }
}
