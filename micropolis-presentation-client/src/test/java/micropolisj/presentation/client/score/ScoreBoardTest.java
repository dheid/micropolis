package micropolisj.presentation.client.score;

import static micropolisj.presentation.client.score.ScoreSamples.board;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class ScoreBoardTest {

  @ParameterizedTest
  @CsvSource({"SCENARIO, ''", "WEEKLY, ''", "AFTER_10_YEARS, DULLSVILLE"})
  void refusesASubjectThatDoesNotFitTheCategory(ScoreCategory category, String subject) {
    assertThatIllegalArgumentException().isThrownBy(() -> board(category, subject));
  }

  @ParameterizedTest
  @ValueSource(ints = {-1, 3})
  void refusesAnUnknownDifficulty(int level) {
    assertThatIllegalArgumentException()
        .isThrownBy(() ->
            new ScoreBoard(
                ScoreCategory.AFTER_10_YEARS, "", GameMode.MODERN, level, /* aided= */ false));
  }
}
