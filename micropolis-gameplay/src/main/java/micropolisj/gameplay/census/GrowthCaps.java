package micropolisj.gameplay.census;

import java.util.function.Predicate;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CensusView;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.setting.CityRule;

/** The caps of the demands, which a city has while it lacks a stadium, seaport or airport. */
@RequiredArgsConstructor
final class GrowthCaps {
  private final CensusView census;
  private final Demand demand;
  private final Predicate<CityRule> rules;

  /** The city learns that it lacks a building when the advisor looks for it. */
  void assessDemandCap(MicropolisMessage message) {
    switch (message) {
      case NEED_STADIUM ->
          demand.assessStadiumNeed(
              census, landmark(CensusCounter.STADIUM, CensusCounter.WORKING_STADIUM));
      case NEED_SEAPORT ->
          demand.assessSeaportNeed(
              census, landmark(CensusCounter.SEAPORT, CensusCounter.WORKING_SEAPORT));
      case NEED_AIRPORT ->
          demand.assessAirportNeed(
              census, landmark(CensusCounter.AIRPORT, CensusCounter.WORKING_AIRPORT));
      default -> {
        // no demand is capped by the other problems
      }
    }
  }

  /**
   * With the rule, a finished building lifts its cap every week, not only when it is looked for.
   */
  void liftBuiltCaps() {
    if (!rules.test(CityRule.LANDMARKS_LIFT_AT_ONCE)) {
      return;
    }
    if (census.get(landmark(CensusCounter.STADIUM, CensusCounter.WORKING_STADIUM)) > 0) {
      demand.setResCap(false);
    }
    if (census.get(landmark(CensusCounter.SEAPORT, CensusCounter.WORKING_SEAPORT)) > 0) {
      demand.setIndCap(false);
    }
    if (census.get(landmark(CensusCounter.AIRPORT, CensusCounter.WORKING_AIRPORT)) > 0) {
      demand.setComCap(false);
    }
  }

  /** With the rule, only a building with power lifts the cap of its demand. */
  private CensusCounter landmark(CensusCounter built, CensusCounter working) {
    return rules.test(CityRule.WORKING_LANDMARKS) ? working : built;
  }
}
