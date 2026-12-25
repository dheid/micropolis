package micropolisj.presentation.client.evaluation;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.testing.ReleaseProbe;
import org.junit.jupiter.api.Test;

class FollowedCityTest {
  private final City city = new City(new Random(1));

  @Test
  void readsTheCityAtOnce() {
    city.getFundCheat().run();

    YearlyValues values = YearlyValues.follow(MeasuredCities.partsOf(city));

    assertThat(values.standing(CityMeasure.FUNDS).value())
        .isEqualTo(city.getBudget().getTotalFunds())
        .isPositive();
  }

  @Test
  void readsTheCityAgainAtAnEvaluation() {
    YearlyValues values = YearlyValues.follow(MeasuredCities.partsOf(city));
    city.getFundCheat().run();

    city.getEvaluation().cityEvaluation();

    assertThat(values.standing(CityMeasure.FUNDS).value())
        .isEqualTo(city.getBudget().getTotalFunds());
  }

  @Test
  void doesNotKeepTheCityAlive() {
    Followed followed = followACity();

    assertThat(followed.map().isReleased()).as("kept by %s", followed.values()).isTrue();
  }

  private static Followed followACity() {
    City other = new City(new Random(2));
    YearlyValues values = YearlyValues.follow(MeasuredCities.partsOf(other));
    return new Followed(values, new ReleaseProbe(other.getCityMap()));
  }
}
