package micropolisj.gameplay.census;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityCondition;
import micropolisj.gameplay.CityEvents;
import micropolisj.gameplay.economy.CityBudget;
import micropolisj.gameplay.power.PowerTally;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.statistics.History;
import org.junit.jupiter.api.Test;

class WorkingLandmarksDemandTest {

  private static final int STADIUM_ADVICE_TIME = 26;
  private static final int SEAPORT_ADVICE_TIME = 28;
  private static final int AIRPORT_ADVICE_TIME = 30;

  private final Census census = new Census();
  private final Demand demand = new Demand();

  private Advisor advisorWith(boolean ruleOn) {
    return new Advisor(
        new CityReadings(census, new PowerTally(), new History(), new CountGrid(0, 0)),
        demand,
        new CityBudget(),
        new CityEvents(),
        rule -> ruleOn && rule == CityRule.WORKING_LANDMARKS,
        () -> GameMode.MODERN);
  }

  private static void advise(Advisor advisor, int cityTime) {
    advisor.advise(new CityCondition(cityTime, 0, 0, 0, 0));
  }

  @Test
  void anUnpoweredStadiumDoesNotLiftTheResidentialCap() {
    census.add(CensusCounter.RESIDENTIAL_POPULATION, 600);
    census.count(CensusCounter.STADIUM);
    advise(advisorWith(true), STADIUM_ADVICE_TIME);

    assertThat(demand.isResCap()).isTrue();
  }

  @Test
  void aPoweredStadiumLiftsTheResidentialCap() {
    census.add(CensusCounter.RESIDENTIAL_POPULATION, 600);
    census.count(CensusCounter.STADIUM);
    census.count(CensusCounter.WORKING_STADIUM);
    advise(advisorWith(true), STADIUM_ADVICE_TIME);

    assertThat(demand.isResCap()).isFalse();
  }

  @Test
  void anUnpoweredSeaportDoesNotLiftTheIndustrialCap() {
    census.add(CensusCounter.INDUSTRIAL_POPULATION, 71);
    census.count(CensusCounter.SEAPORT);
    advise(advisorWith(true), SEAPORT_ADVICE_TIME);

    assertThat(demand.isIndCap()).isTrue();
  }

  @Test
  void aPoweredSeaportLiftsTheIndustrialCap() {
    census.add(CensusCounter.INDUSTRIAL_POPULATION, 71);
    census.count(CensusCounter.WORKING_SEAPORT);
    advise(advisorWith(true), SEAPORT_ADVICE_TIME);

    assertThat(demand.isIndCap()).isFalse();
  }

  @Test
  void anUnpoweredAirportDoesNotLiftTheCommercialCap() {
    census.add(CensusCounter.COMMERCIAL_POPULATION, 101);
    census.count(CensusCounter.AIRPORT);
    advise(advisorWith(true), AIRPORT_ADVICE_TIME);

    assertThat(demand.isComCap()).isTrue();
  }

  @Test
  void aPoweredAirportLiftsTheCommercialCap() {
    census.add(CensusCounter.COMMERCIAL_POPULATION, 101);
    census.count(CensusCounter.WORKING_AIRPORT);
    advise(advisorWith(true), AIRPORT_ADVICE_TIME);

    assertThat(demand.isComCap()).isFalse();
  }

  @Test
  void withTheRuleOffAnUnpoweredBuildingStillLiftsTheCap() {
    census.add(CensusCounter.RESIDENTIAL_POPULATION, 600);
    census.count(CensusCounter.STADIUM);
    advise(advisorWith(false), STADIUM_ADVICE_TIME);

    assertThat(demand.isResCap()).isFalse();
  }
}
