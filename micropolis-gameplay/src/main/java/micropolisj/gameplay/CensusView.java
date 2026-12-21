package micropolisj.gameplay;

import micropolisj.gameplay.view.TripStatistics;

/** Read access to the numbers of the last map scan. */
public interface CensusView {

  int get(CensusCounter counter);

  /** -1 too many already, 0 just right, 1 not enough. */
  int getNeedHospital();

  /** -1 too many already, 0 just right, 1 not enough. */
  int getNeedChurch();

  /** How the trips of the last year ended. */
  TripStatistics getTrips();
}
