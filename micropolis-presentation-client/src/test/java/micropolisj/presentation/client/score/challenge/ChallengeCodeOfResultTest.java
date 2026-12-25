package micropolisj.presentation.client.score.challenge;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.score.RunOrigin;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.score.ScoreEntry;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

/** The challenge of a result of the list. */
class ChallengeCodeOfResultTest {

  private static ScoreEntry result(
      ScoreCategory category, String subject, boolean aided, @Nullable RunOrigin origin) {
    ScoreBoard board = new ScoreBoard(category, subject, GameMode.CLASSIC, 2, aided);
    return new ScoreEntry(
        1, board, 9000, LocalDate.of(2026, 12, 25), "Springfield", List.of(), origin);
  }

  private static RunOrigin newMap() {
    return new RunOrigin(RunStart.NEW_MAP, 42);
  }

  @Test
  void repeatsTheSeedTheBoardAndTheValue() {
    ScoreEntry entry = result(ScoreCategory.AFTER_25_YEARS, "", /* aided= */ false, newMap());

    assertThat(ChallengeCode.fromResult(entry))
        .contains(new ChallengeCode(42, 2, GameMode.CLASSIC, ScoreCategory.AFTER_25_YEARS, 9000));
  }

  @Test
  void offersNoneForAResultWithAids() {
    ScoreEntry entry = result(ScoreCategory.AFTER_25_YEARS, "", /* aided= */ true, newMap());

    assertThat(ChallengeCode.fromResult(entry)).isEmpty();
  }

  @Test
  void offersNoneForAResultWithoutAnOrigin() {
    ScoreEntry entry = result(ScoreCategory.AFTER_25_YEARS, "", /* aided= */ false, null);

    assertThat(ChallengeCode.fromResult(entry)).isEmpty();
  }

  @Test
  void offersNoneForTheMapOfTheWeek() {
    ScoreEntry entry =
        result(
            ScoreCategory.WEEKLY,
            "2027-W03",
            /* aided= */ false,
            new RunOrigin(RunStart.WEEKLY, 42));

    assertThat(ChallengeCode.fromResult(entry)).isEmpty();
  }
}
