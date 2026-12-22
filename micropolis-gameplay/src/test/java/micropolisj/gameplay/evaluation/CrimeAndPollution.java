package micropolisj.gameplay.evaluation;

import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.view.CityAverages;

/** A city whose only averages are crime and pollution. */
@RequiredArgsConstructor
final class CrimeAndPollution implements CityAverages {
  private final int crime;
  private final int pollution;

  @Override
  public int getCrimeAverage() {
    return crime;
  }

  @Override
  public int getPollutionAverage() {
    return pollution;
  }

  @Override
  public int getHomePollutionAverage() {
    return 0;
  }

  @Override
  public int getLandValueAverage() {
    return 0;
  }

  @Override
  public int getTrafficAverage() {
    return 0;
  }
}
