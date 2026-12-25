package micropolisj.presentation.client.score.listing;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.score.RunOrigin;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.challenge.ChallengeCode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The text that challenges a friend to beat a result. */
class ResultDetailsChallengeTest {

  private final Locale before = Locale.getDefault();

  @BeforeEach
  void speakEnglish() {
    Locale.setDefault(Locale.US);
  }

  @AfterEach
  void restoreTheLanguage() {
    Locale.setDefault(before);
  }

  private static ResultDetails told(boolean aided) {
    ScoreBoard board = new ScoreBoard(ScoreCategory.AFTER_10_YEARS, "", GameMode.MODERN, 1, aided);
    ScoreEntry entry =
        new ScoreEntry(
            1,
            board,
            9000,
            LocalDate.of(2026, 12, 25),
            "Springfield",
            List.of(),
            new RunOrigin(RunStart.NEW_MAP, 42));
    return ResultStory.told(List.of(entry), 0);
  }

  @Test
  void namesTheValueTheCategoryAndTheCode() {
    String code =
        new ChallengeCode(42, 1, GameMode.MODERN, ScoreCategory.AFTER_10_YEARS, 9000).write();

    assertThat(told(false).challenge())
        .contains(
            "My result in \u201cAfter 10 Years\u201d of Micropolis: 9,000 points."
                + " Can you beat it on the same map? Code: "
                + code);
  }

  @Test
  void offersNoneForAResultWithAids() {
    assertThat(told(true).challenge()).isEmpty();
  }
}
