package micropolisj.gameplay.census;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CensusCounter;
import org.junit.jupiter.api.Test;

class CensusTest {

  private final Census census = new Census();

  @Test
  void countsOneAtATime() {
    census.count(CensusCounter.ROAD);
    census.count(CensusCounter.ROAD);

    assertThat(census.get(CensusCounter.ROAD)).isEqualTo(2);
  }

  @Test
  void addsPopulations() {
    census.add(CensusCounter.RESIDENTIAL_POPULATION, 8);
    census.add(CensusCounter.RESIDENTIAL_POPULATION, 16);

    assertThat(census.get(CensusCounter.RESIDENTIAL_POPULATION)).isEqualTo(24);
  }

  @Test
  void clearingForgetsTheCounts() {
    census.count(CensusCounter.STADIUM);

    census.clear();

    assertThat(census.get(CensusCounter.STADIUM)).isZero();
  }

  @Test
  void aCityWithMorePeopleThanItsHospitalsServeNeedsOne() {
    census.add(CensusCounter.RESIDENTIAL_POPULATION, 256);

    census.assessNeeds();

    assertThat(census.getNeedHospital()).isEqualTo(1);
  }

  @Test
  void aCityWithChurchesAndNoPeopleHasTooMany() {
    census.count(CensusCounter.CHURCH);

    census.assessNeeds();

    assertThat(census.getNeedChurch()).isEqualTo(-1);
  }

  @Test
  void remembersTheCountsForTheBudgetBeyondTheNextScan() {
    census.count(CensusCounter.RAIL);
    census.rememberForBudget(30);

    census.clear();

    assertThat(census.getBudgetCensus()).isEqualTo(new BudgetCensus(30, 0, 1, 0, 0));
  }
}
