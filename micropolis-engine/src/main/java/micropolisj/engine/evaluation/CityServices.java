package micropolisj.engine.evaluation;

import micropolisj.engine.CensusCounter;
import micropolisj.engine.Micropolis;

/** What the city spends against its problems, to tell the player what made a difference. */
record CityServices(
    int policeStations, int policeEffect, int fireStations, int fireEffect, int rails) {

  static CityServices capture(Micropolis city) {
    return new CityServices(
        city.getCensus().get(CensusCounter.POLICE_STATION),
        city.getBudget().getPoliceEffect(),
        city.getCensus().get(CensusCounter.FIRE_STATION),
        city.getBudget().getFireEffect(),
        city.getCensus().get(CensusCounter.RAIL));
  }

  /** Whether more is done against the problem than before. */
  boolean grewAgainst(CityProblem problem, CityServices before) {
    return switch (problem) {
      case CRIME -> policeStations > before.policeStations || policeEffect > before.policeEffect;
      case FIRE -> fireStations > before.fireStations || fireEffect > before.fireEffect;
      case TRAFFIC -> rails > before.rails;
      case POLLUTION, HOUSING, TAXES, UNEMPLOYMENT -> false;
    };
  }
}
