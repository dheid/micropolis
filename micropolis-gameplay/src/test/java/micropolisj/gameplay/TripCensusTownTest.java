package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** The share of the trips that arrive, in a running city (#1274). */
class TripCensusTownTest {

  private static final int NEW_CITY_TICKS = 100;
  private static final int YEARS_OF_TICKS = 3000;

  @Test
  void aCityHasNoShareBeforeItsFirstYearEnds() {
    City city = TownFixture.town(3);

    TownFixture.tick(city, NEW_CITY_TICKS);

    assertThat(city.getCensus().getTrips().getArrivedPercent()).isEmpty();
  }

  @Test
  void aTownThatRanForYearsKnowsTheShareOfItsTrips() {
    City city = TownFixture.town(3);

    TownFixture.tick(city, YEARS_OF_TICKS);

    assertThat(city.getCensus().getTrips().getArrivedPercent()).isPresent();
  }
}
