package micropolisj.presentation.client.score.announcing;

import static micropolisj.presentation.client.score.ScoreCategory.AFTER_50_YEARS;
import static micropolisj.presentation.client.score.ScoreCategory.RACE_TO_100_000;
import static micropolisj.presentation.client.score.ScoreCategory.RACE_TO_10_000;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Locale;
import micropolisj.presentation.client.score.keeping.EnteredResult;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** What a notice says comes next, and about which earlier value. */
class ResultMarkTest {

  private final Locale before = Locale.getDefault();

  @BeforeEach
  void speakEnglish() {
    Locale.setDefault(Locale.US);
  }

  @AfterEach
  void restoreTheLanguage() {
    Locale.setDefault(before);
  }

  private static String detail(EnteredResult result) {
    return ResultWording.notice(List.of(result)).detail();
  }

  @Test
  void namesNoMarkAfterTheLastYear() {
    assertThat(detail(Results.first(AFTER_50_YEARS, 1))).isEqualTo("1 point.");
  }

  @Test
  void saysHowMuchSoonerARaceWasWon() {
    assertThat(detail(Results.after(RACE_TO_10_000, 98, 101)))
        .isEqualTo(
            "2 years and 2 weeks, 3 weeks faster than your best city."
                + "\n\nThe next mark is 50,000 residents.");
  }

  @Test
  void namesNoMarkAfterTheLastPopulation() {
    assertThat(detail(Results.first(RACE_TO_100_000, 96))).isEqualTo("2 years.");
  }

  @Test
  void doesNotCallTheEarlierResultOfThisCityAnotherCity() {
    assertThat(detail(Results.ofOwnRun(AFTER_50_YEARS, 900, 800)))
        .isEqualTo("900 points, 100 points more than this city had before.");
  }

  @Test
  void doesNotCallTheEarlierTimeOfThisCityAnotherCity() {
    assertThat(detail(Results.ofOwnRun(RACE_TO_100_000, 96, 97)))
        .isEqualTo("2 years, 1 week faster than this city was before.");
  }
}
