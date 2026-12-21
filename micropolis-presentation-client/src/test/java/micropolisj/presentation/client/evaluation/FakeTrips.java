package micropolisj.presentation.client.evaluation;

import java.util.OptionalInt;
import lombok.Getter;
import lombok.Setter;
import micropolisj.gameplay.view.TripStatistics;

/** The trips of a city with the shares a test sets. */
@Getter
@Setter
final class FakeTrips implements TripStatistics {
  private OptionalInt arrivedPercent = OptionalInt.empty();
  private OptionalInt arrivedPercentBefore = OptionalInt.empty();

  @Override
  public int getTripsWithoutDestination() {
    return 0;
  }

  @Override
  public int getTripsWithoutRoad() {
    return 0;
  }
}
