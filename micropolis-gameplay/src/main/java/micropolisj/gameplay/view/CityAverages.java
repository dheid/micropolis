package micropolisj.gameplay.view;

/** The averages over the whole map as of the last scans, by which the city is judged. */
public interface CityAverages {

  int getCrimeAverage();

  int getPollutionAverage();

  int getLandValueAverage();

  int getTrafficAverage();
}
