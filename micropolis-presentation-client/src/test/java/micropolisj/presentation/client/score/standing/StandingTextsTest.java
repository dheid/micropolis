package micropolisj.presentation.client.score.standing;

import static micropolisj.presentation.client.score.ScoreCategory.AFTER_10_YEARS;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StandingTextsTest {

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

  private static Standing behind(int toNext) {
    return new Standing(3, 12, 2, toNext, 75, /* best= */ false);
  }

  @Test
  void tellsThePlace() {
    assertThat(StandingTexts.place(behind(1))).isEqualTo("Place 3 of 12");
  }

  @Test
  void tellsOnePointToTheNextPlace() {
    assertThat(StandingTexts.next(behind(1), AFTER_10_YEARS)).contains("Only 1 point to place 2");
  }

  @Test
  void groupsManyPoints() {
    assertThat(StandingTexts.next(behind(1200), AFTER_10_YEARS))
        .contains("Only 1,200 points to place 2");
  }

  @Test
  void tellsOnePointInGerman() {
    Locale.setDefault(Locale.GERMANY);

    assertThat(StandingTexts.next(behind(1), AFTER_10_YEARS))
        .contains("Nur noch 1 Punkt bis Platz 2");
  }

  @Test
  void tellsManyPointsInGerman() {
    Locale.setDefault(Locale.GERMANY);

    assertThat(StandingTexts.next(behind(1200), AFTER_10_YEARS))
        .contains("Nur noch 1.200 Punkte bis Platz 2");
  }

  @Test
  void hasNoNextPlaceForTheFirst() {
    assertThat(StandingTexts.next(FIRST, AFTER_10_YEARS)).isEmpty();
  }
}
