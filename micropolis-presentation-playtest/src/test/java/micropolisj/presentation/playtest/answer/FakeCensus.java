package micropolisj.presentation.playtest.answer;

import java.util.OptionalInt;
import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CensusView;
import micropolisj.gameplay.view.TripStatistics;

/** The census of a city whose last year of trips ended with a given share. */
record FakeCensus(CensusView real, OptionalInt arrivedPercent)
    implements CensusView, TripStatistics {

  @Override
  public int get(CensusCounter counter) {
    return real.get(counter);
  }

  @Override
  public int getNeedHospital() {
    return real.getNeedHospital();
  }

  @Override
  public int getNeedChurch() {
    return real.getNeedChurch();
  }

  @Override
  public TripStatistics getTrips() {
    return this;
  }

  @Override
  public OptionalInt getArrivedPercent() {
    return arrivedPercent;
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
