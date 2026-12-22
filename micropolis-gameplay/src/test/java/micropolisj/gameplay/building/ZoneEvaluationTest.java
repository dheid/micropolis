package micropolisj.gameplay.building;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ZoneEvaluationTest {

  @ParameterizedTest
  @CsvSource({
    "-1, 100, 0, -3000",
    "1, 0, 0, -3000",
    "1, 10, 50, -3000",
    "1, 100, 0, 200",
    "0, 120, 20, 200",
    "1, 250, 0, 3000"
  })
  void scoresResidentialPlacesByCleanLandValue(
      int traffic, int landValue, int pollution, int score) {
    assertThat(ZoneEvaluation.residential(traffic, landValue, pollution)).isEqualTo(score);
  }

  @ParameterizedTest
  @CsvSource({"-1, 80, -3000", "0, 80, 80", "1, -20, -20"})
  void scoresCommercialPlacesByTheCommercialRate(int traffic, int rate, int score) {
    assertThat(ZoneEvaluation.commercial(traffic, rate)).isEqualTo(score);
  }

  @ParameterizedTest
  @CsvSource({"-1, -1000", "0, 0", "1, 0"})
  void scoresIndustrialPlacesByRoadAccessOnly(int traffic, int score) {
    assertThat(ZoneEvaluation.industrial(traffic)).isEqualTo(score);
  }

  @ParameterizedTest
  @CsvSource({
    "29, 0, 0",
    "30, 0, 1",
    "79, 0, 1",
    "80, 0, 2",
    "149, 0, 2",
    "150, 0, 3",
    "90, 61, 0"
  })
  void classifiesCleanLandValue(int landValue, int pollution, int valueClass) {
    assertThat(ZoneEvaluation.landValueClass(landValue, pollution)).isEqualTo(valueClass);
  }

  @ParameterizedTest
  @CsvSource({
    "1, 90, 0, 2",
    "1, 89, 0, 1",
    "2, 69, 0, 1",
    "2, 70, 0, 2",
    "0, 200, 0, 1",
    "3, 0, 0, 2",
    "1, 100, 11, 1"
  })
  void movesTheClassByOneStepOnlyPastALimit(
      int current, int landValue, int pollution, int renovated) {
    assertThat(ZoneEvaluation.renovatedClass(current, landValue, pollution)).isEqualTo(renovated);
  }

  @Test
  void addsFourPointsPerVisit() {
    assertThat(ZoneEvaluation.visited(-20, 48)).isEqualTo(172);
  }

  @Test
  void treatsLandMorePollutedThanValuableAsWorthless() {
    assertThat(ZoneEvaluation.residential(1, 0, 255)).isEqualTo(-3000);
  }
}
