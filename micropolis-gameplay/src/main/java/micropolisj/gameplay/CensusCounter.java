package micropolisj.gameplay;

/** What the map scan counts in a city. */
public enum CensusCounter {
  POWERED_ZONE,
  UNPOWERED_ZONE,
  ROAD,
  RAIL,
  FIRE,
  RESIDENTIAL_ZONE,
  COMMERCIAL_ZONE,
  INDUSTRIAL_ZONE,
  RESIDENTIAL_POPULATION,
  COMMERCIAL_POPULATION,
  INDUSTRIAL_POPULATION,
  HOSPITAL,
  CHURCH,
  POLICE_STATION,
  FIRE_STATION,
  STADIUM,
  COAL_PLANT,
  NUCLEAR_PLANT,
  SEAPORT,
  AIRPORT,

  /** A stadium with power; the plain counter also counts a dark one (#1306). */
  WORKING_STADIUM,
  WORKING_SEAPORT,
  WORKING_AIRPORT,

  /** A seaport that touches water, with or without power (#1399). */
  COASTAL_SEAPORT,

  /** A wind power plant (#398). */
  WIND_PLANT,

  /** A solar power plant (#1143). */
  SOLAR_PLANT,
  MUSEUM,
  TRAIN_STATION,
  OPEN_AIR_STAGE,
  LARGE_PARK,
  CITY_HALL
}
