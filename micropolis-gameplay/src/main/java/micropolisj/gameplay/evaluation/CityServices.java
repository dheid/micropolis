package micropolisj.gameplay.evaluation;

import micropolisj.gameplay.CensusCounter;

/** What the city spends against its problems, to tell the player what made a difference. */
record CityServices(
    int policeStations, int policeEffect, int fireStations, int fireEffect, int rails) {

  static CityServices capture(CityReadings city) {
    return new CityServices(
        city.census().get(CensusCounter.POLICE_STATION),
        city.budget().getPoliceEffect(),
        city.census().get(CensusCounter.FIRE_STATION),
        city.budget().getFireEffect(),
        city.census().get(CensusCounter.RAIL));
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
