package micropolisj.playtest;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.engine.Micropolis;
import org.junit.jupiter.api.Test;

class CityChecksTest {

  private final Micropolis city = BrokenCities.empty();

  @Test
  void findsNothingInAnEmptyCity() {
    assertThat(CityChecks.inspect(city)).isEmpty();
  }

  @Test
  void findsNegativeFunds() {
    city.setFunds(-1);

    assertThat(CityChecks.inspect(city))
        .extracting(Observation::check)
        .containsExactly(Check.FUNDS);
  }

  @Test
  void findsANegativePopulation() {
    city.setComPop(-1);

    assertThat(CityChecks.inspect(city))
        .extracting(Observation::check)
        .containsExactly(Check.POPULATION);
  }
}
