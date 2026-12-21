package micropolisj.presentation.client.evaluation;

import java.util.OptionalInt;
import micropolisj.gameplay.view.TripStatistics;

/** The trips of a view that has no census: nothing is known, nothing shows. */
final class NoTrips implements TripStatistics {

  @Override
  public OptionalInt getArrivedPercent() {
    return OptionalInt.empty();
  }

  @Override
  public OptionalInt getArrivedPercentBefore() {
    return OptionalInt.empty();
  }

  @Override
  public int getTripsWithoutDestination() {
    return 0;
  }

  @Override
  public int getTripsWithoutRoad() {
    return 0;
  }
}
