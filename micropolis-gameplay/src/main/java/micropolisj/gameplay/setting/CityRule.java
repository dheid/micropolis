package micropolisj.gameplay.setting;

import static micropolisj.gameplay.setting.RuleEffect.SHOWN_ONLY;
import static micropolisj.gameplay.setting.RuleEffect.SIMULATION;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * A deviation of the modern mode from the rules of the original, each a switch of its own. The city
 * file stores the bit of each rule that is on, so a bit is never used again for another rule, and
 * at most 64 rules fit. Each rule also says what it changes, its {@link RuleEffect}.
 */
@RequiredArgsConstructor
// One constant per rule, and a new rule always adds one: the rules are one closed set, stored as
// the bits of one number and listed by values(), so splitting the enum would only split that set.
@SuppressWarnings("PMD.ExcessivePublicCount")
public enum CityRule {
  /** Roads and rails that a power line crosses decay like the others and leave the line (#438). */
  DECAYING_POWER_CROSSINGS(0, SIMULATION),

  /** The query tool names hospitals, churches, parks and the smoke of coal plants (#439). */
  EXACT_QUERY_NAMES(1, SHOWN_ONLY),

  /** An earthquake opens a notice with its place, like the other disasters (#492). */
  EARTHQUAKE_NOTICE(2, SHOWN_ONLY),

  /**
   * Ships turn back where they cannot go on and aircraft pass each other, so that a crash is only
   * caused by a monster, a tornado or the Disasters menu (#1410).
   */
  CAREFUL_PILOTS(43, SIMULATION),

  /**
   * A monster turns towards its target, not to a random side, and tramples on to other places
   * before it goes home.
   */
  PURPOSEFUL_MONSTER(50, SIMULATION),

  /** A tornado follows a winding track in any direction instead of creeping south-east. */
  TORNADO_TRACK(51, SIMULATION),

  /**
   * Ships and trains go straight on where they can, a helicopter flies on to another place once it
   * reached one, and aircraft do not swing between two headings.
   */
  STEADY_COURSES(52, SIMULATION),

  /** Pollution falls smoothly with the distance from its source (#403). */
  GAUSSIAN_POLLUTION(3, SIMULATION),

  /** Woods and parks take pollution out of the air around them (#1302). */
  GREEN_FILTERS_POLLUTION(49, SIMULATION),

  /** The wind carries the pollution one block downwind (#1329). */
  WIND_DRIFTS_POLLUTION(61, SIMULATION),

  /** Police and fire stations protect what they reach along roads (#394). */
  ROAD_BOUND_COVERAGE(4, SIMULATION),

  /** A trip takes the cheapest route to its destination instead of a random walk (#391). */
  CHEAPEST_ROUTES(5, SIMULATION),

  /** A road costs a trip more the busier it is; needs {@link #CHEAPEST_ROUTES} (#392). */
  CONGESTION_COSTS(6, SIMULATION),

  /**
   * Shops and industry that trips reach grow more readily; needs {@link #CHEAPEST_ROUTES} (#393).
   */
  VISITS_DRIVE_GROWTH(7, SIMULATION),

  /** Rails count as roads in the advice "More roads required" (#1257). */
  RAILS_COUNT_AS_ROADS(8, SHOWN_ONLY),

  /** A city can borrow money and pays interest on the debt; repaying always works (#1186). */
  MUNICIPAL_LOAN(9, SIMULATION),

  /**
   * A rail has a capacity: trips fill it and a busy line costs more; needs {@link #CHEAPEST_ROUTES}
   * (#1303).
   */
  RAIL_CAPACITY(10, SIMULATION),

  /**
   * A shop or factory that is full of visits sends further trips on to the next one; needs {@link
   * #CHEAPEST_ROUTES} and {@link #VISITS_DRIVE_GROWTH} (#1285).
   */
  FULL_DESTINATIONS(11, SIMULATION),

  /**
   * A busy rail line pollutes and lowers the land value beside it; needs {@link #RAIL_CAPACITY} and
   * {@link #CHEAPEST_ROUTES} (#1304).
   */
  RAIL_NOISE(12, SIMULATION),

  /** Only a stadium, seaport or airport with power lifts the cap of its demand (#1306). */
  WORKING_LANDMARKS(13, SIMULATION),

  /**
   * A zone with a positive score never shrinks and one with a negative score never grows (#1309).
   */
  STEADY_ZONES(14, SIMULATION),

  /** A zone with eight houses becomes an apartment block without a dense neighborhood (#1307). */
  HOUSES_GROW_INTO_BLOCKS(16, SIMULATION),

  /** Every seaport lifts the demand for industry and every airport that for commerce (#1322). */
  PORT_TRADE(15, SIMULATION),

  /**
   * Only a seaport that touches water brings trade; needs {@link #PORT_TRADE}. An inland seaport
   * still lifts the cap of industry (#1399).
   */
  SEA_TRADE_NEEDS_WATER(36, SIMULATION),

  /** A hospital and a church needed together take separate plots; the church waits (#1310). */
  SEPARATE_SERVICE_PLOTS(17, SIMULATION),

  /** A hospital or church disappears only when the city has two too many of it (#1413). */
  STEADY_SERVICES(41, SIMULATION),

  /** The problem "housing" follows the demand for homes, not the land value (#1316). */
  HOUSING_FROM_DEMAND(18, SIMULATION),

  /**
   * Approval and problem votes follow the score and the severities instead of being rolled (#1321).
   */
  EXACT_SURVEYS(19, SIMULATION),

  /** Residents who leave cost the score only the share that left (#1388). */
  LOSSES_COUNT_BY_SHARE(40, SIMULATION),

  /** Where the fire department covers a burning tile well, the fire jumps half as often (#1314). */
  FIRE_CONTAINMENT(20, SIMULATION),

  /** Fire jumps downwind twice as often and never upwind (#1330). */
  WIND_SPREADS_FIRE(62, SIMULATION),

  /** A money shortage is shared by roads, fire department and police in equal parts (#1320). */
  SHARED_SHORTAGE(21, SIMULATION),

  /** A nuclear plant that the fire department covers well never melts down by chance (#1318). */
  PROTECTED_REACTORS(22, SIMULATION),

  /** No fire breaks out by chance where the fire department covers the place well (#1299). */
  FIRE_PREVENTION(48, SIMULATION),

  /** No disaster strikes by chance for two years after one did (#1300). */
  DISASTER_RESPITE(47, SIMULATION),

  /** The bulldozer clears a radioactive tile for a high price (#1319). */
  RADIATION_CLEANUP(24, SIMULATION),

  /**
   * When the power runs short, the tiles nearest to a plant keep it and the far end of the grid
   * goes dark (#1315).
   */
  NEAREST_POWER_FIRST(25, SIMULATION),

  /**
   * Every power grid lives on the plants that are connected to it, instead of all grids sharing the
   * capacity of all plants of the city (#1409). It has an effect only together with {@link
   * #NEAREST_POWER_FIRST}, because only that walk treats all plants of a grid alike.
   */
  SEPARATE_POWER_GRIDS(45, SIMULATION),

  /** A hospital, a church and a stadium raise the land value around them like woods (#1311). */
  VALUED_PUBLIC_BUILDINGS(23, SIMULATION),

  /** A fountain raises the land value around it like a lawn of the park tool (#1397). */
  FOUNTAINS_ARE_GREEN(44, SIMULATION),

  /**
   * The center of the city, from which land value and the attraction of shops are measured, moves
   * at most one tile per scan towards the center of mass of the zones (#1312).
   */
  SLOW_CITY_CENTER(26, SIMULATION),

  /**
   * A built-up district is a small center of its own: its land is valued from the zones around it,
   * also far from the center of the city (#1398).
   */
  DISTRICT_CENTERS(46, SIMULATION),

  /**
   * The unemployment of the city raises the crime of every place by up to 31, so that work for the
   * residents lowers crime like a police station does (#1313).
   */
  UNEMPLOYMENT_CRIME(27, SIMULATION),

  /**
   * A zone that a tool action of the player connects to a plant, or cuts off, gets or loses its
   * power at once instead of with the scans of the next two weeks (#1371).
   */
  POWER_FLOWS_AT_ONCE(28, SIMULATION),

  /**
   * A trip starts on whichever road around its zone leads to a destination most cheaply, not always
   * on the first one; needs {@link #CHEAPEST_ROUTES} (#1412).
   */
  TRIPS_USE_ALL_ROADS(29, SIMULATION),

  /** A demand moves three times as fast while it is on its way back to 0 (#1385). */
  DEMAND_TURNS_QUICKLY(30, SIMULATION),

  /**
   * A stadium, seaport or airport lifts the cap of its demand within a week of being ready, not
   * only when the advisor looks for it (#1379).
   */
  LANDMARKS_LIFT_AT_ONCE(32, SIMULATION),

  /**
   * With a police and a fire station and both departments at full strength, the tax rate pulls the
   * demand down as if it were one percent lower (#1374).
   */
  SERVICES_ATTRACT(34, SIMULATION),

  /**
   * A residential or industrial zone with residents or work grows only while its trips can reach a
   * destination, also in a step without a trip; needs {@link #CHEAPEST_ROUTES} (#1372).
   */
  REACHABLE_DESTINATIONS(31, SIMULATION),

  /**
   * A residential, commercial or industrial zone whose center is hit by fire, a flood, a monster or
   * a tornado stays zoned: it is empty and grows again (#1411).
   */
  RUINED_ZONES_REGROW(39, SIMULATION),

  /**
   * A residential, commercial or industrial zone without a road or rail beside it behaves like one
   * without power: it never grows and declines slowly (#1389).
   */
  ZONES_NEED_ROADS(33, SIMULATION),

  /**
   * A powered full-size home or shop takes, over time, the look that fits its clean land value;
   * only its picture changes (#1380).
   */
  BUILDINGS_FOLLOW_NEIGHBORHOOD(35, SIMULATION),

  /**
   * The citizens complain about taxes only as far as the rate slows the growth of the city (#1387).
   */
  FAIR_TAXES_ACCEPTED(38, SIMULATION),

  /** An industrial zone grows more readily beside other industrial zones (#1373). */
  INDUSTRIAL_CLUSTERS(37, SIMULATION),

  /** The citizens complain about the pollution where they live, not on empty land (#1386). */
  POLLUTION_AT_HOMES(42, SIMULATION),

  /** The wind power plant can be built: clean, but it supplies little power (#398). */
  WIND_POWER(53, SIMULATION),

  /** The solar power plant can be built: clean and without upkeep, but dear and large (#1143). */
  SOLAR_POWER(54, SIMULATION),

  /**
   * The museum, the open-air stage and the large park can be built, and culture raises the land
   * value around them (#396, #1141).
   */
  CULTURE(55, SIMULATION),

  /**
   * The train station can be built (#1145). With {@link #CHEAPEST_ROUTES}, trips use rails only
   * between stations with power, and a step on a rail costs half a step of road (#400).
   */
  TRAIN_STATIONS(57, SIMULATION),

  /**
   * People walk to and from a train station with power up to 6 tiles away, so that it serves a
   * district without a road; needs {@link #TRAIN_STATIONS} and {@link #CHEAPEST_ROUTES}.
   */
  WALK_TO_STATIONS(59, SIMULATION),

  /** The city hall can be built; with power it counts as another city center (#397). */
  CITY_HALLS(56, SIMULATION),

  /**
   * The wide road can be built (#1144). With cheapest routes and congestion costs, trips prefer it
   * and fill it a quarter as much as a road (#399).
   */
  WIDE_ROADS(58, SIMULATION),

  /**
   * Each city class that the city reaches lets the player place one landmark, a decoration without
   * any effect on the city (#265).
   */
  LANDMARK_REWARDS(60, SIMULATION);

  @Getter private final int bit;
  private final RuleEffect effect;

  /** Whether the rule changes the simulation, so that using it can make points easier to get. */
  public boolean changesSimulation() {
    return effect == SIMULATION;
  }
}
