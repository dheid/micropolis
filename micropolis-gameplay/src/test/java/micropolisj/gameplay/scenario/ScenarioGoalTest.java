package micropolisj.gameplay.scenario;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Pins the win conditions of {@code DoScenarioScore} in {@code s_msg.c} of the original, including
 * the exact thresholds, which decide between winning and losing.
 */
class ScenarioGoalTest {

  private static CityStanding standing(
      int cityClass, int cityScore, int trafficAverage, int crimeAverage) {
    return new CityStanding(cityClass, cityScore, trafficAverage, crimeAverage);
  }

  @Test
  void countsACapitalAsTooSmallForAMetropolis() {
    assertThat(ScenarioGoal.GROWN_TO_METROPOLIS.isMetBy(standing(3, 999, 0, 0))).isFalse();
  }

  @Test
  void countsAMetropolisAsGrownUp() {
    assertThat(ScenarioGoal.GROWN_TO_METROPOLIS.isMetBy(standing(4, 0, 999, 999))).isTrue();
  }

  @Test
  void callsTrafficUnderControlBelowAnAverageOfEighty() {
    assertThat(ScenarioGoal.TRAFFIC_UNDER_CONTROL.isMetBy(standing(0, 0, 79, 999))).isTrue();
  }

  @Test
  void callsAnAverageTrafficOfEightyTooHeavy() {
    assertThat(ScenarioGoal.TRAFFIC_UNDER_CONTROL.isMetBy(standing(5, 999, 80, 0))).isFalse();
  }

  @Test
  void callsCrimeUnderControlBelowAnAverageOfSixty() {
    assertThat(ScenarioGoal.CRIME_UNDER_CONTROL.isMetBy(standing(0, 0, 999, 59))).isTrue();
  }

  @Test
  void callsAnAverageCrimeOfSixtyTooHigh() {
    assertThat(ScenarioGoal.CRIME_UNDER_CONTROL.isMetBy(standing(5, 999, 0, 60))).isFalse();
  }

  @Test
  void callsACityWellRunAboveTheRatingOfANewOne() {
    assertThat(ScenarioGoal.GOOD_CITY_RATING.isMetBy(standing(0, 501, 999, 999))).isTrue();
  }

  @Test
  void callsTheRatingOfANewCityTooLow() {
    assertThat(ScenarioGoal.GOOD_CITY_RATING.isMetBy(standing(5, 500, 0, 0))).isFalse();
  }

  @ParameterizedTest
  @CsvSource({
    "GROWN_TO_METROPOLIS, 4",
    "TRAFFIC_UNDER_CONTROL, 80",
    "CRIME_UNDER_CONTROL, 60",
    "GOOD_CITY_RATING, 500"
  })
  void tellsItsThreshold(ScenarioGoal goal, int threshold) {
    assertThat(goal.threshold()).isEqualTo(threshold);
  }
}
