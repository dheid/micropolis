package micropolisj.presentation.client.bestcity;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Collections;
import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LeadTest {

  private final Locale earlier = Locale.getDefault();

  @AfterEach
  void restoreTheLanguage() {
    Locale.setDefault(earlier);
  }

  @Test
  void comparesTheSameYearOfTheBestCourse() {
    assertThat(Lead.over(List.of(10, 500), List.of(List.of(0, 200), List.of(0, 300))))
        .contains(new Lead(200));
  }

  @Test
  void isEmptyWhenTheBestCourseIsShorterThoughAWeakerOneGoesOn() {
    List<Integer> best = Collections.nCopies(10, 900);
    List<Integer> weaker = Collections.nCopies(30, 100);

    assertThat(Lead.over(Collections.nCopies(12, 1), List.of(best, weaker))).isEmpty();
  }

  @Test
  void keepsToTheCityThatPeakedHighestThoughAnotherLedEarlier() {
    assertThat(Lead.over(List.of(0), List.of(List.of(300, 300), List.of(100, 900))))
        .contains(new Lead(-100));
  }

  @Test
  void takesTheLongerOfTwoCoursesWithTheSamePeak() {
    List<Integer> atTwoYears = List.of(900, 800);
    List<Integer> atThreeYears = List.of(900, 800, 700);

    assertThat(Lead.over(List.of(1, 1, 1000), List.of(atTwoYears, atThreeYears)))
        .contains(new Lead(300));
  }

  @Test
  void passesOverAResultWithoutACourse() {
    assertThat(Lead.over(List.of(5), List.of(List.of(), List.of(2)))).contains(new Lead(3));
  }

  @Test
  void isEmptyBeforeTheFirstYear() {
    assertThat(Lead.over(List.of(), List.of(List.of(1)))).isEmpty();
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {"1200|1,200 points ahead", "-300|300 points behind", "1|1 point ahead", "0|level"})
  void saysAheadBehindAndLevelInWords(int points, String text) {
    Locale.setDefault(Locale.ENGLISH);

    assertThat(new Lead(points).text()).isEqualTo(text);
  }

  @Test
  void groupsTheDigitsAsTheLanguageDoes() {
    Locale.setDefault(Locale.GERMAN);

    assertThat(new Lead(-1200).text()).isEqualTo("1.200 Punkte zurück");
  }
}
