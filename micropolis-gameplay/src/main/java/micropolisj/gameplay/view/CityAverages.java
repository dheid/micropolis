package micropolisj.gameplay.view;

/** The averages over the whole map as of the last scans, by which the city is judged. */
public interface CityAverages {

  int getCrimeAverage();

  int getPollutionAverage();

  /** The pollution where the citizens live: each home weighs as much as it has residents. */
  int getHomePollutionAverage();

  int getLandValueAverage();

  int getTrafficAverage();
}
