package micropolisj.presentation.client.score;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class ScoreCategoryTest {

  @ParameterizedTest
  @EnumSource(names = {"RACE_TO_10_000", "RACE_TO_50_000", "RACE_TO_100_000"})
  void ranksTheShorterRaceFirst(ScoreCategory category) {
    assertThat(category.compare(100, 200)).isNegative();
  }

  @ParameterizedTest
  @EnumSource(names = {"AFTER_10_YEARS", "AFTER_25_YEARS", "AFTER_50_YEARS", "SCENARIO", "WEEKLY"})
  void ranksMorePointsFirst(ScoreCategory category) {
    assertThat(category.compare(200, 100)).isNegative();
  }
}
