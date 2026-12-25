package micropolisj.presentation.client.score.standing;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The praise and the share of a result. */
class StandingPraiseTest {

  private static final Standing FIRST = new Standing(1, 3, 0, 0, 100, /* best= */ true);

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
  void praisesTheBestResult() {
    assertThat(StandingTexts.best(FIRST)).contains("Your best so far");
  }

  @Test
  void doesNotPraiseAnotherResult() {
    assertThat(StandingTexts.best(new Standing(2, 5, 1, 1, 75, /* best= */ false))).isEmpty();
  }

  @Test
  void tellsTheShareFromFiveResultsOn() {
    Standing ofFive = new Standing(2, 5, 1, 1, 75, /* best= */ false);

    assertThat(StandingTexts.share(ofFive)).contains("Better than 75% of your cities");
  }

  @Test
  void keepsTheShareToItselfBelowFiveResults() {
    Standing ofFour = new Standing(2, 4, 1, 1, 66, /* best= */ false);

    assertThat(StandingTexts.share(ofFour)).isEmpty();
  }
}
