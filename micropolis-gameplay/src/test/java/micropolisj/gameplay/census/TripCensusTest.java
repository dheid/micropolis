package micropolisj.gameplay.census;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.OptionalInt;
import org.junit.jupiter.api.Test;

class TripCensusTest {

  private static final int ARRIVED = 1;
  private static final int WITHOUT_DESTINATION = 0;
  private static final int WITHOUT_ROAD = -1;

  private final TripCensus census = new TripCensus();

  private void record(int result, int times) {
    for (int i = 0; i < times; i++) {
      census.record(result);
    }
  }

  @Test
  void threeOfFourTripsThatArrivedAreSeventyFivePercent() {
    record(ARRIVED, 3);
    record(WITHOUT_DESTINATION, 1);

    census.closeYear();

    assertThat(census.getArrivedPercent()).hasValue(75);
  }

  @Test
  void aYearWithoutTripsHasNoShare() {
    census.closeYear();

    assertThat(census.getArrivedPercent()).isEmpty();
  }

  @Test
  void aNewCityHasNoShare() {
    assertThat(census.getArrivedPercent()).isEqualTo(OptionalInt.empty());
  }

  @Test
  void theRunningYearIsNotShownYet() {
    record(ARRIVED, 5);

    assertThat(census.getArrivedPercent()).isEmpty();
  }

  @Test
  void aLaterYearReplacesTheEarlierOne() {
    record(ARRIVED, 1);
    record(WITHOUT_ROAD, 1);
    census.closeYear();
    record(ARRIVED, 4);
    census.closeYear();

    assertThat(census.getArrivedPercent()).hasValue(100);
  }

  @Test
  void tripsWithoutDestinationOrRoadAreCountedApart() {
    record(WITHOUT_DESTINATION, 2);
    record(WITHOUT_ROAD, 3);
    census.closeYear();

    assertThat(census.getTripsWithoutDestination()).isEqualTo(2);
  }

  @Test
  void tripsWithoutARoadAreCountedApart() {
    record(WITHOUT_DESTINATION, 2);
    record(WITHOUT_ROAD, 3);
    census.closeYear();

    assertThat(census.getTripsWithoutRoad()).isEqualTo(3);
  }

  @Test
  void clearingForgetsTheLastYear() {
    record(ARRIVED, 2);
    census.closeYear();

    census.clear();

    assertThat(census.getArrivedPercent()).isEmpty();
  }
}
