package micropolisj.presentation.client.score;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.util.stream.Stream;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

class BoardPathTest {

  static Stream<Arguments> boards() {
    return Stream.of(
        Arguments.of(
            "after-10-years/none/modern/medium", board(ScoreCategory.AFTER_10_YEARS, "", 1)),
        Arguments.of(
            "race-to-100-000/none/classic/hard",
            new ScoreBoard(
                ScoreCategory.RACE_TO_100_000, "", GameMode.CLASSIC, 2, /* aided= */ false)),
        Arguments.of(
            "scenario/san-francisco/modern/easy",
            board(ScoreCategory.SCENARIO, "san_francisco", 0)),
        Arguments.of("weekly/2026-w52/modern/medium", board(ScoreCategory.WEEKLY, "2026-W52", 1)));
  }

  private static ScoreBoard board(ScoreCategory category, String subject, int level) {
    return new ScoreBoard(category, subject, GameMode.MODERN, level, /* aided= */ false);
  }

  @ParameterizedTest
  @MethodSource("boards")
  void writesTheBoardAsItsPath(String path, ScoreBoard board) {
    assertThat(BoardPath.write(board)).isEqualTo(path);
  }

  @ParameterizedTest
  @MethodSource("boards")
  void readsThePathAsItsBoard(String path, ScoreBoard board) {
    assertThat(BoardPath.read(path)).contains(board);
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "",
        "after-10-years/none/modern",
        "after-10-years/none/modern/medium/",
        "after-10-years/none/modern/medium/all",
        "after-10-years/bern/modern/medium",
        "after_10_years/none/modern/medium",
        "After-10-Years/none/modern/medium",
        "after-10-years/none/Modern/medium",
        "after-10-years/none/modern/1",
        "after-11-years/none/modern/medium",
        "scenario/none/modern/easy",
        "scenario/hamburg/modern/easy",
        "scenario/san_francisco/modern/easy",
        "weekly/none/modern/medium",
        "weekly/2026-W52/modern/medium",
        "weekly/2027-w53/modern/medium",
        "weekly/2027-w00/modern/medium",
        "after-10-years/none/modern/medium\n",
        "../none/modern/medium"
      })
  void refusesWhatIsNoPathOfABoard(String path) {
    assertThat(BoardPath.read(path)).isEmpty();
  }

  @Test
  void hasNoPathForAidedResults() {
    ScoreBoard aided =
        new ScoreBoard(ScoreCategory.AFTER_10_YEARS, "", GameMode.MODERN, 0, /* aided= */ true);

    assertThatIllegalArgumentException().isThrownBy(() -> BoardPath.write(aided));
  }
}
