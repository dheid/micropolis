package micropolisj.engine;

import lombok.RequiredArgsConstructor;

/** Shows a census to readers without letting them count. */
@RequiredArgsConstructor
final class ReadOnlyCensus implements CensusView {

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
}
