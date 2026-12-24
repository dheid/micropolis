package micropolisj.gameplay.setting;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * A balancing value that can differ from city to city (docs/MODS.md); {@link Tuning} holds the
 * changed ones. The defaults are the values of the original game, or of the modern mode for what
 * the original does not have. The key names the value in the files of mods, so it never changes.
 */
@Getter
@AllArgsConstructor
public enum Tunable {
  /** The price of clearing a tile or a building, also of a tile that another tool clears. */
  BULLDOZER_COST("toolCost.bulldozer", 1),
  /** The price of clearing one radioactive tile: ten road tiles, as much as it cost to build. */
  DECONTAMINATION_COST("toolCost.decontamination", 100),
  WIRE_COST("toolCost.wire", 5),
  UNDERWATER_WIRE_COST("toolCost.underwaterWire", 25),
  ROAD_COST("toolCost.road", 10),
  BRIDGE_COST("toolCost.bridge", 50),
  WIDE_ROAD_COST("toolCost.wideRoad", 30),
  RAIL_COST("toolCost.rail", 20),
  RAIL_TUNNEL_COST("toolCost.railTunnel", 100),
  RESIDENTIAL_COST("toolCost.residential", 100),
  COMMERCIAL_COST("toolCost.commercial", 100),
  INDUSTRIAL_COST("toolCost.industrial", 100),
  FIRE_STATION_COST("toolCost.fireStation", 500),
  POLICE_STATION_COST("toolCost.policeStation", 500),
  STADIUM_COST("toolCost.stadium", 5000),
  PARK_COST("toolCost.park", 10),
  SEAPORT_COST("toolCost.seaport", 3000),
  COAL_POWER_COST("toolCost.coalPower", 3000),
  NUCLEAR_POWER_COST("toolCost.nuclearPower", 5000),
  WIND_POWER_COST("toolCost.windPower", 500),
  SOLAR_POWER_COST("toolCost.solarPower", 4000),
  MUSEUM_COST("toolCost.museum", 2000),
  STAGE_COST("toolCost.stage", 1500),
  LARGE_PARK_COST("toolCost.largePark", 800),
  TRAIN_STATION_COST("toolCost.trainStation", 1500),
  CITY_HALL_COST("toolCost.cityHall", 5000),
  AIRPORT_COST("toolCost.airport", 10_000);

  /**
   * The highest price of a tool. A stroke over the whole map that pays it twice for each tile, for
   * clearing and for building, still fits into an int.
   */
  private static final int MAX_TOOL_COST = 50_000;

  private final String key;
  private final int defaultValue;
  private final int minimum;
  private final int maximum;

  /** The price of a tool, which may be free. */
  Tunable(String key, int defaultCost) {
    this(key, defaultCost, 0, MAX_TOOL_COST);
  }
}
