package micropolisj.gameplay.state;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Which parts the state of a checkpoint holds. A part that is added later raises the layout and is
 * synced with {@link StateCursor#since}, so that the checkpoints written before keep their order.
 * Never insert a part without a new layout, and never renumber or remove one, because the files
 * written by earlier games keep the numbers.
 */
@RequiredArgsConstructor
public enum StateLayout {

  /** The state of the first timeline files (#1151). */
  TIMELINES(1),

  /** Adds the stations each coverage of fire and police spreads along roads (#1185). */
  STATION_LISTS(2),

  /** Adds the visits of the trips (#1242). */
  VISITS(3),

  /** Adds the loan of the city (#1186). */
  LOAN(4),

  /** Adds the averages that tell whether the traffic of a road rises or eases (#1273). */
  TRAFFIC_TREND(5),

  /** Adds the counts of how the trips of the zones ended (#1274). */
  TRIP_CENSUS(6),

  /** Adds the series of the traffic average in the history of the city (#1280). */
  TRAFFIC_HISTORY(7),

  /** Adds the share of trips that arrived in the year before the last one (#1275). */
  TRIP_HISTORY(8),

  /** Adds the counts of the stadiums, seaports and airports that have power (#1306). */
  WORKING_COUNTERS(9),

  /** Adds whether the center of the city can be trusted as a starting point (#1312). */
  CITY_CENTER(10),

  /** Adds the count of the seaports that touch water (#1399). */
  COASTAL_SEAPORTS(11),

  /** Adds the traffic of the rails, which shared the cells of the roads before. */
  RAIL_TRAFFIC(12),

  /** Adds the capacity and the use of the power plants (#1286). */
  POWER_SUPPLY(13),

  /** Adds what holds the demand of each zone kind back (#1292). */
  DEMAND_BRAKES(14),

  /** Adds the series of the power use in the history of the city (#1288). */
  POWER_HISTORY(15),

  /** Adds the votes on the problems of the evaluation before the latest one (#1294). */
  EARLIER_VOTES(16),

  /** Adds what besides the problems cost the score the most points (#1381). */
  GREATEST_LOSS(17),

  /** Adds the tax rate, workplaces and homes of the year a problem of the city appeared (#1317). */
  PROBLEM_GROWTH(18),

  /** Adds the tax rate of the year before, which the chronicle compares with (#1296). */
  TAX_RATE(19),

  /** Adds when the last disaster struck by chance (#1300). */
  DISASTER_RESPITE(20),

  /** Adds the counts of the zones with and without power, which tell an outage (#1400). */
  ZONE_POWER_COUNTS(21),

  /** Adds the count of the wind power plants (#398). */
  WIND_PLANTS(22),

  /** Adds the count of the solar power plants (#1143). */
  SOLAR_PLANTS(23),

  /** Adds the count of the museums and the culture coverage (#396). */
  MUSEUMS(24),

  /** Adds the count of the train stations (#1145). */
  TRAIN_STATIONS(25),

  /** Adds the counts of the open-air stages and large parks (#1141). */
  CULTURE_BUILDINGS(26),

  /** Adds the count of the city halls and the halls that are centers of the city (#397). */
  CITY_HALLS(27),

  /** Adds the goals the player chose and the progress towards them (#1405). */
  GOALS(28),

  /** Adds the falling years of the land value of each part of the city (#1336). */
  LAND_VALUE_DECLINE(29);

  /** The layout of every checkpoint the game takes. */
  public static final StateLayout CURRENT = LAND_VALUE_DECLINE;

  /**
   * The layouts the first timeline files may hold, the newest first. They do not say which one,
   * because the layout was numbered only from {@link #VISITS} on.
   */
  public static final List<StateLayout> UNNUMBERED = List.of(VISITS, STATION_LISTS, TIMELINES);

  /** The number that files keep. */
  @Getter private final int number;

  /** The layout of this number, unless a newer game wrote it. */
  public static Optional<StateLayout> numbered(int number) {
    return Arrays.stream(values()).filter(layout -> layout.number == number).findFirst();
  }

  /** Whether a state of this layout holds the parts the other layout added. */
  public boolean includes(StateLayout other) {
    return number >= other.number;
  }
}
