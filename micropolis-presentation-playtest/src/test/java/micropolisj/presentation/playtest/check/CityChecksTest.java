package micropolisj.presentation.playtest.check;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.City;
import micropolisj.presentation.playtest.BrokenCities;
import org.junit.jupiter.api.Test;

class CityChecksTest {

  private final City city = BrokenCities.empty();

  @Test
  void findsNothingInAnEmptyCity() {
    assertThat(CityChecks.inspect(InspectedCities.from(city))).isEmpty();
  }

  @Test
  void findsNegativeFunds() {
    city.getBudget().setTotalFunds(-1);

    assertThat(CityChecks.inspect(InspectedCities.from(city)))
        .extracting(Observation::check)
        .containsExactly(Check.FUNDS);
  }

  @Test
  void findsANegativePopulation() {
    assertThat(CityChecks.negativePopulation(5, -1, 0))
        .map(Observation::check)
        .contains(Check.POPULATION);
  }
}
