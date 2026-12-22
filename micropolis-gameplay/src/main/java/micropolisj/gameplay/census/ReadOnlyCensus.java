package micropolisj.gameplay.census;

import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CensusView;
import micropolisj.gameplay.view.TripStatistics;

/** Shows a census to readers without letting them count. */
@RequiredArgsConstructor
public final class ReadOnlyCensus implements CensusView {

  private final CensusView census;

  @Override
  public int get(CensusCounter counter) {
    return census.get(counter);
  }

  @Override
  public int getNeedHospital() {
    return census.getNeedHospital();
  }

  @Override
  public int getNeedChurch() {
    return census.getNeedChurch();
  }

  @Override
  public TripStatistics getTrips() {
    return census.getTrips();
  }
}
