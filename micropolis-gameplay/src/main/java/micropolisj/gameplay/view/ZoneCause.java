package micropolisj.gameplay.view;

/**
 * Why a place is as the query tool finds it: what keeps a zone from growing or pollutes a tile. The
 * front end names each cause together with what the player can do about it.
 */
public enum ZoneCause {
  /** No road or rail touches the zone, so its trips cannot start. */
  NO_ROAD,
  /**
   * No road touches the zone and no train station with power is in reach, so its trips cannot
   * start; instead of {@link #NO_ROAD} where people walk to stations.
   */
  NO_ROAD_OR_STATION,
  /** A road touches the zone, but its trips find no destination within reach. */
  NO_DESTINATION_IN_REACH,
  /** The zone gets no power. */
  NO_POWER,
  /** The city does not ask for more zones of this kind. */
  NO_DEMAND,
  /** The seaport touches no water, so no ship reaches it and it brings no trade. */
  PORT_WITHOUT_WATER,
  /** The commercial zone is as large as its land value allows. */
  LAND_VALUE_LIMITS_SIZE,
  /** The eight houses wait for a denser neighborhood before they become a block. */
  SPARSE_NEIGHBORHOOD,
  /** The roads around the place are jammed. */
  HEAVY_TRAFFIC,
  /** Industrial zones pollute the place. */
  INDUSTRY_NEARBY,
  /** A coal power plant pollutes the place. */
  COAL_PLANT_NEARBY,
  /** Roads pollute the place. */
  BUSY_ROADS_NEARBY,
  /** Fire or radioactive waste pollutes the place. */
  WASTE_OR_FIRE_NEARBY,
  /** The place is polluted, but no source stands close. */
  POLLUTION_DRIFTS_IN,
  /** No police station covers the place well. */
  FEW_POLICE,
  /** The place is far from the center of the city, which keeps the land cheap. */
  REMOTE_LOCATION,
  /** Busy rail lines pollute the place. */
  BUSY_RAILS_NEARBY
}
