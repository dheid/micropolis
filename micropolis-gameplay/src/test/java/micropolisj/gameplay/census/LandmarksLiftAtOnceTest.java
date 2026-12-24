package micropolisj.gameplay.census;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.EnumSet;
import java.util.Set;
import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityCondition;
import micropolisj.gameplay.CityEvents;
import micropolisj.gameplay.economy.CityBudget;
import micropolisj.gameplay.power.PowerTally;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.statistics.History;
import org.junit.jupiter.api.Test;

class LandmarksLiftAtOnceTest {

  /** A week of the advisor's cycle of 64 weeks in which it looks for none of the landmarks. */
  private static final int OTHER_WEEK = 27;

  private final Census census = new Census();
  private final Demand demand = new Demand();

  private void advise(CityRule... on) {
    Set<CityRule> rules = EnumSet.noneOf(CityRule.class);
    rules.addAll(Set.of(on));
    new Advisor(
            new CityReadings(census, new PowerTally(), new History(), new CountGrid(0, 0)),
            demand,
            new CityBudget(),
            new CityEvents(),
            rules::contains,
            () -> GameMode.MODERN)
        .advise(new CityCondition(OTHER_WEEK, 0, 0, 0, 0));
  }

  @Test
  void aStadiumLiftsTheResidentialCapInAnyWeek() {
    demand.setResCap(true);
    census.count(CensusCounter.STADIUM);
    advise(CityRule.LANDMARKS_LIFT_AT_ONCE);

    assertThat(demand.isResCap()).isFalse();
  }

  @Test
  void aSeaportLiftsTheIndustrialCapInAnyWeek() {
    demand.setIndCap(true);
    census.count(CensusCounter.SEAPORT);
    advise(CityRule.LANDMARKS_LIFT_AT_ONCE);

    assertThat(demand.isIndCap()).isFalse();
  }

  @Test
  void anAirportLiftsTheCommercialCapInAnyWeek() {
    demand.setComCap(true);
    census.count(CensusCounter.AIRPORT);
    advise(CityRule.LANDMARKS_LIFT_AT_ONCE);

    assertThat(demand.isComCap()).isFalse();
  }

  @Test
  void anUnpoweredStadiumKeepsTheCapWhenOnlyWorkingLandmarksCount() {
    demand.setResCap(true);
    census.count(CensusCounter.STADIUM);
    advise(CityRule.LANDMARKS_LIFT_AT_ONCE, CityRule.WORKING_LANDMARKS);

    assertThat(demand.isResCap()).isTrue();
  }

  @Test
  void aPoweredStadiumLiftsTheCapWhenOnlyWorkingLandmarksCount() {
    demand.setResCap(true);
    census.count(CensusCounter.STADIUM);
    census.count(CensusCounter.WORKING_STADIUM);
    advise(CityRule.LANDMARKS_LIFT_AT_ONCE, CityRule.WORKING_LANDMARKS);

    assertThat(demand.isResCap()).isFalse();
  }

  @Test
  void aMissingStadiumSetsNoCapBeforeItsWeek() {
    census.add(CensusCounter.RESIDENTIAL_POPULATION, 600);
    advise(CityRule.LANDMARKS_LIFT_AT_ONCE);

    assertThat(demand.isResCap()).isFalse();
  }

  @Test
  void withoutTheRuleTheCapWaitsForItsWeek() {
    demand.setResCap(true);
    census.count(CensusCounter.STADIUM);
    advise();

    assertThat(demand.isResCap()).isTrue();
  }
}
