package micropolisj.gameplay.census;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.setting.CityRule;
import org.junit.jupiter.api.Test;

class UnemploymentTest {

  @Test
  void ratesACityWithoutJobsAsZero() {
    assertThat(Unemployment.rating(500, 0, 0)).isZero();
  }

  @Test
  void ratesTheResidentsPerJobSurplusUpTo255() {
    assertThat(Unemployment.rating(18, 1, 1)).isEqualTo(31);
  }

  @Test
  void capsTheRatingAt255() {
    assertThat(Unemployment.rating(1000, 1, 0)).isEqualTo(255);
  }

  @Test
  void ratesMoreJobsThanResidentsBelowZero() {
    assertThat(Unemployment.rating(0, 10, 10)).isNegative();
  }

  @Test
  void takesTheRatingOfTheCensusForTheCrimeWithTheRuleOn() {
    Census census = busyCensus();

    assertThat(Unemployment.crimeRating(census, rule -> rule == CityRule.UNEMPLOYMENT_CRIME))
        .isEqualTo(31);
  }

  @Test
  void takesNoRatingForTheCrimeWithTheRuleOff() {
    assertThat(Unemployment.crimeRating(busyCensus(), rule -> false)).isZero();
  }

  private static Census busyCensus() {
    Census census = new Census();
    census.add(CensusCounter.RESIDENTIAL_POPULATION, 18);
    census.add(CensusCounter.COMMERCIAL_POPULATION, 1);
    census.add(CensusCounter.INDUSTRIAL_POPULATION, 1);
    return census;
  }
}
