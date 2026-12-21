package micropolisj.gameplay.evaluation;

import micropolisj.gameplay.view.CityAverages;

/** Averages with a land value of 100 and nothing else. */
final class FlatAverages implements CityAverages {
  @Override
  public int getCrimeAverage() {
    return 0;
  }

  @Override
  public int getPollutionAverage() {
    return 0;
  }

  @Override
  public int getLandValueAverage() {
    return 100;
  }

  @Override
  public int getTrafficAverage() {
    return 0;
  }
}
