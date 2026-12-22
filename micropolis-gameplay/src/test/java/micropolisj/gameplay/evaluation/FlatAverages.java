package micropolisj.gameplay.evaluation;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import micropolisj.gameplay.view.CityAverages;

/** Averages with a land value of 100 and, unless given, no pollution, crime or traffic. */
@NoArgsConstructor
@AllArgsConstructor
final class FlatAverages implements CityAverages {
  @Getter private int pollutionAverage;
  @Getter private int homePollutionAverage;

  @Override
  public int getCrimeAverage() {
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
