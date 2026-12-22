package micropolisj.gameplay;

import micropolisj.gameplay.view.TripStatistics;

/** Read access to the numbers of the last map scan. */
public interface CensusView {

  int get(CensusCounter counter);

  /** -2 two or more too many, -1 one too many, 0 just right, 1 one or more missing (#1413). */
  int getNeedHospital();

  /** -2 two or more too many, -1 one too many, 0 just right, 1 one or more missing (#1413). */
  int getNeedChurch();

  /** How the trips of the last year ended. */
  TripStatistics getTrips();
}
