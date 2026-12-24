package micropolisj.presentation.client.rules;

import com.google.common.collect.ImmutableList;
import java.util.List;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.setting.CityRule;

/**
 * The groups of the rules of the modern mode in the rules dialog, with the rules of each in the
 * order the dialog lists them. The grouping is a matter of presentation, so it lives here and not
 * with the rules; a new {@link CityRule} is added to its group here, and {@code RuleGroupTest}
 * fails until it is.
 */
@RequiredArgsConstructor
public enum RuleGroup {
  GROWTH("rules.group.growth"),
  TRAFFIC_AND_POWER("rules.group.traffic_and_power"),
  CITY_SERVICES("rules.group.city_services"),
  DISASTERS("rules.group.disasters");

  /** The key of the name of the group in the bundle. */
  @Getter private final String textKey;

  /** The rules of the group in the order of the dialog. */
  public List<CityRule> getRules() {
    return switch (this) {
      case GROWTH ->
          ImmutableList.of(
              CityRule.VISITS_DRIVE_GROWTH,
              CityRule.DEMAND_TURNS_QUICKLY,
              CityRule.SERVICES_ATTRACT,
              CityRule.WORKING_LANDMARKS,
              CityRule.LANDMARKS_LIFT_AT_ONCE,
              CityRule.PORT_TRADE,
              CityRule.SEA_TRADE_NEEDS_WATER,
              CityRule.VALUED_PUBLIC_BUILDINGS,
              CityRule.FOUNTAINS_ARE_GREEN,
              CityRule.STEADY_ZONES,
              CityRule.HOUSES_GROW_INTO_BLOCKS,
              CityRule.BUILDINGS_FOLLOW_NEIGHBORHOOD,
              CityRule.SEPARATE_SERVICE_PLOTS,
              CityRule.SLOW_CITY_CENTER,
              CityRule.DISTRICT_CENTERS,
              CityRule.CITY_HALLS,
              CityRule.INDUSTRIAL_CLUSTERS);
      case TRAFFIC_AND_POWER ->
          ImmutableList.of(
              CityRule.CHEAPEST_ROUTES,
              CityRule.TRIPS_USE_ALL_ROADS,
              CityRule.REACHABLE_DESTINATIONS,
              CityRule.CONGESTION_COSTS,
              CityRule.RAILS_COUNT_AS_ROADS,
              CityRule.RAIL_CAPACITY,
              CityRule.TRAIN_STATIONS,
              CityRule.WALK_TO_STATIONS,
              CityRule.WIDE_ROADS,
              CityRule.FULL_DESTINATIONS,
              CityRule.RAIL_NOISE,
              CityRule.DECAYING_POWER_CROSSINGS,
              CityRule.WIND_POWER,
              CityRule.SOLAR_POWER,
              CityRule.NEAREST_POWER_FIRST,
              CityRule.SEPARATE_POWER_GRIDS,
              CityRule.POWER_FLOWS_AT_ONCE,
              CityRule.ZONES_NEED_ROADS);
      case CITY_SERVICES ->
          ImmutableList.of(
              CityRule.ROAD_BOUND_COVERAGE,
              CityRule.CULTURE,
              CityRule.LANDMARK_REWARDS,
              CityRule.STEADY_SERVICES,
              CityRule.MUNICIPAL_LOAN,
              CityRule.SHARED_SHORTAGE,
              CityRule.UNEMPLOYMENT_CRIME,
              CityRule.EXACT_QUERY_NAMES,
              CityRule.HOUSING_FROM_DEMAND,
              CityRule.POLLUTION_AT_HOMES,
              CityRule.FAIR_TAXES_ACCEPTED,
              CityRule.EXACT_SURVEYS,
              CityRule.LOSSES_COUNT_BY_SHARE);
      case DISASTERS ->
          ImmutableList.of(
              CityRule.EARTHQUAKE_NOTICE,
              CityRule.DISASTER_RESPITE,
              CityRule.CAREFUL_PILOTS,
              CityRule.PURPOSEFUL_MONSTER,
              CityRule.TORNADO_TRACK,
              CityRule.STEADY_COURSES,
              CityRule.GAUSSIAN_POLLUTION,
              CityRule.GREEN_FILTERS_POLLUTION,
              CityRule.WIND_DRIFTS_POLLUTION,
              CityRule.FIRE_PREVENTION,
              CityRule.FIRE_CONTAINMENT,
              CityRule.WIND_SPREADS_FIRE,
              CityRule.RUINED_ZONES_REGROW,
              CityRule.PROTECTED_REACTORS,
              CityRule.RADIATION_CLEANUP);
    };
  }

  /** The group that holds the rule. */
  public static RuleGroup containing(CityRule rule) {
    for (RuleGroup group : values()) {
      if (group.getRules().contains(rule)) {
        return group;
      }
    }
    throw new IllegalArgumentException("No group holds the rule " + rule);
  }
}
