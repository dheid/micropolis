package micropolisj.gameplay.census;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CensusCounter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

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

  @ParameterizedTest
  @CsvSource({"1, 0", "2, -1", "3, -2", "4, -2"})
  void hospitalsAboveDemandAreOneOrTwoTooMany(int hospitals, int need) {
    census.add(CensusCounter.RESIDENTIAL_POPULATION, 256);
    census.add(CensusCounter.HOSPITAL, hospitals);

    census.assessNeeds();

    assertThat(census.getNeedHospital()).isEqualTo(need);
  }

  @ParameterizedTest
  @CsvSource({"1, 0", "2, -1", "3, -2", "4, -2"})
  void churchesAboveDemandAreOneOrTwoTooMany(int churches, int need) {
    census.add(CensusCounter.RESIDENTIAL_POPULATION, 256);
    census.add(CensusCounter.CHURCH, churches);

    census.assessNeeds();

    assertThat(census.getNeedChurch()).isEqualTo(need);
  }

  @Test
  void aCityThatNeedsTwoHospitalsAndHasNoneStillNeedsOne() {
    census.add(CensusCounter.RESIDENTIAL_POPULATION, 512);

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
