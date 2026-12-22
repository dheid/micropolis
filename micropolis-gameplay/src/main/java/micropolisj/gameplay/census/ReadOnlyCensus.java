package micropolisj.gameplay.census;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CensusView;
import micropolisj.gameplay.view.PowerSupply;
import micropolisj.gameplay.view.ScanNumbers;
import micropolisj.gameplay.view.TripStatistics;

/**
 * Shows a census to readers without letting them count, together with the power supply, whose
 * numbers the last scans counted too.
 */
@RequiredArgsConstructor
public final class ReadOnlyCensus implements ScanNumbers {

  private final CensusView census;

  @Getter private final PowerSupply powerSupply;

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
