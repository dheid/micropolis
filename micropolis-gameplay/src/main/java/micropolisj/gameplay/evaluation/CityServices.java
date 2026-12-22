package micropolisj.gameplay.evaluation;

import micropolisj.gameplay.CensusCounter;

/** What the city does against its problems, to tell the player what made a difference. */
record CityServices(
    int policeStations,
    int policeEffect,
    int fireStations,
    int fireEffect,
    int rails,
    int taxRate,
    int workplaces,
    int residentialZones) {

  static CityServices capture(CityReadings city) {
    return new CityServices(
        city.census().get(CensusCounter.POLICE_STATION),
        city.budget().getPoliceEffect(),
        city.census().get(CensusCounter.FIRE_STATION),
        city.budget().getFireEffect(),
        city.census().get(CensusCounter.RAIL),
        city.budget().getCityTax(),
        city.census().get(CensusCounter.COMMERCIAL_ZONE)
            + city.census().get(CensusCounter.INDUSTRIAL_ZONE),
        city.census().get(CensusCounter.RESIDENTIAL_ZONE));
  }

  /** Whether more is done against the problem than before. */
  boolean grewAgainst(CityProblem problem, CityServices before) {
    return switch (problem) {
      case CRIME -> policeStations > before.policeStations || policeEffect > before.policeEffect;
      case FIRE -> fireStations > before.fireStations || fireEffect > before.fireEffect;
      case TRAFFIC -> rails > before.rails;
      case TAXES -> taxRate < before.taxRate;
      case UNEMPLOYMENT -> workplaces > before.workplaces;
      case HOUSING -> residentialZones > before.residentialZones;
      // the census counts nothing that cleans the air
      case POLLUTION -> false;
    };
  }
}
