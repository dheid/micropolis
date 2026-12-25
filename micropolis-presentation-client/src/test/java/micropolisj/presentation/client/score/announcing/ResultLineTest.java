package micropolisj.presentation.client.score.announcing;

import static micropolisj.presentation.client.score.ScoreCategory.AFTER_10_YEARS;
import static micropolisj.presentation.client.score.ScoreCategory.RACE_TO_10_000;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import micropolisj.presentation.client.score.standing.Standing;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The lines of the messages about results and about a lost scenario. */
class ResultLineTest {

  private final Locale before = Locale.getDefault();

  private static final Standing FOURTH = new Standing(4, 12, 3, 300, 70, /* best= */ false);

  private static final Standing FIRST = new Standing(1, 1, 0, 0, 0, /* best= */ true);

  @BeforeEach
  void speakEnglish() {
    Locale.setDefault(Locale.US);
  }

  @AfterEach
  void restoreTheLanguage() {
    Locale.setDefault(before);
  }

  @Test
  void tellsThePlaceAndWhatIsMissingToTheNextOne() {
    assertThat(ResultWording.line(Results.after(AFTER_10_YEARS, 35_000, 40_000), FOURTH))
        .isEqualTo("After 10 Years: 35,000 points. Place 4 of 12. Only 300 points to place 3.");
  }

  @Test
  void tellsThePlaceOfARaceInWeeks() {
    Standing late = new Standing(4, 12, 3, 2, 70, /* best= */ false);

    assertThat(ResultWording.line(Results.after(RACE_TO_10_000, 98, 90), late))
        .isEqualTo(
            "Race to 10,000 Residents: 2 years and 2 weeks. Place 4 of 12."
                + " Only 2 weeks to place 3.");
  }

  @Test
  void keepsTheWholeNewsInTheLineOfARecord() {
    assertThat(ResultWording.line(Results.after(AFTER_10_YEARS, 35_000, 30_800), FIRST))
        .isEqualTo(
            "New Record – After 10 Years: 35,000 points, 4,200 points more than your best city.");
  }

  @Test
  void countsNoEqualValueAsARecord() {
    assertThat(ResultWording.isNews(Results.after(AFTER_10_YEARS, 5, 5))).isFalse();
  }

  @Test
  void countsAShorterRaceAsNews() {
    assertThat(ResultWording.isNews(Results.after(RACE_TO_10_000, 5, 6))).isTrue();
  }
}
