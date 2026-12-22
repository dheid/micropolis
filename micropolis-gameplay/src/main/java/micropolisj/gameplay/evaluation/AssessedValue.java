package micropolisj.gameplay.evaluation;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CensusView;

/** The assessed value of a city: what its roads, rails and public buildings are worth. */
final class AssessedValue {

  /** In thousands, as the other factors: a wind plant is worth what it costs. */
  private static final int WIND_PLANT_VALUE = 500;

  private static final int SOLAR_PLANT_VALUE = 4000;
  private static final int MUSEUM_VALUE = 2000;
  private static final int TRAIN_STATION_VALUE = 1500;
  private static final int OPEN_AIR_STAGE_VALUE = 1500;
  private static final int LARGE_PARK_VALUE = 800;
  private static final int CITY_HALL_VALUE = 5000;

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
    z += census.get(CensusCounter.WIND_PLANT) * WIND_PLANT_VALUE;
    z += census.get(CensusCounter.SOLAR_PLANT) * SOLAR_PLANT_VALUE;
    z += census.get(CensusCounter.MUSEUM) * MUSEUM_VALUE;
    z += census.get(CensusCounter.TRAIN_STATION) * TRAIN_STATION_VALUE;
    z += census.get(CensusCounter.OPEN_AIR_STAGE) * OPEN_AIR_STAGE_VALUE;
    z += census.get(CensusCounter.LARGE_PARK) * LARGE_PARK_VALUE;
    z += census.get(CensusCounter.CITY_HALL) * CITY_HALL_VALUE;
    return z * 1000;
  }
}
