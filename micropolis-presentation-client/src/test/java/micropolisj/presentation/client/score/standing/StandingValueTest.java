package micropolisj.presentation.client.score.standing;

import static micropolisj.presentation.client.score.ScoreCategory.AFTER_10_YEARS;
import static micropolisj.presentation.client.score.ScoreCategory.RACE_TO_10_000;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** How a result or a distance is written. */
class StandingValueTest {

  private Locale earlier;

  @BeforeEach
  void speakEnglish() {
    earlier = Locale.getDefault();
    Locale.setDefault(Locale.US);
  }

  @AfterEach
  void restoreTheLanguage() {
    Locale.setDefault(earlier);
  }

  @Test
  void tellsAShortRaceInWeeks() {
    assertThat(StandingTexts.value(47, RACE_TO_10_000)).isEqualTo("47 weeks");
  }

  @Test
  void tellsALongRaceInYearsAndWeeks() {
    assertThat(StandingTexts.value(300, RACE_TO_10_000)).isEqualTo("6 years and 12 weeks");
  }

  @Test
  void leavesOutTheWeeksOfFullYears() {
    assertThat(StandingTexts.value(48, RACE_TO_10_000)).isEqualTo("1 year");
  }

  @Test
  void tellsNoPoints() {
    assertThat(StandingTexts.value(0, AFTER_10_YEARS)).isEqualTo("0 points");
  }
}
