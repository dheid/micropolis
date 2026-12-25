package micropolisj.presentation.client.score;

import static micropolisj.presentation.client.score.ScoreSamples.DAY;
import static micropolisj.presentation.client.score.ScoreSamples.TEN_YEARS;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

class ScoreEntryTest {

  @Test
  void refusesANegativeValue() {
    assertThatIllegalArgumentException().isThrownBy(() -> entry(-1, DAY, "a", List.of()));
  }

  @Test
  void refusesADayOutsideTheCalendarOfFourDigitYears() {
    LocalDate day = LocalDate.of(10_000, 1, 1);

    assertThatIllegalArgumentException().isThrownBy(() -> entry(1, day, "a", List.of()));
  }

  @Test
  void refusesACityNameLongerThanAFileName() {
    String name = "a".repeat(256);

    assertThatIllegalArgumentException().isThrownBy(() -> entry(1, DAY, name, List.of()));
  }

  @Test
  void refusesMoreYearsThanARunCounts() {
    List<Integer> course = Collections.nCopies(101, 1);

    assertThatIllegalArgumentException().isThrownBy(() -> entry(1, DAY, "a", course));
  }

  @Test
  void refusesNegativePointsInTheCourse() {
    assertThatIllegalArgumentException().isThrownBy(() -> entry(1, DAY, "a", List.of(-1)));
  }

  @Test
  void keepsItsOwnCopyOfTheCourse() {
    List<Integer> course = new ArrayList<>(List.of(1));
    ScoreEntry entry = entry(1, DAY, "a", course);

    course.add(2);

    assertThat(entry.course()).containsExactly(1);
  }

  private static ScoreEntry entry(int value, LocalDate day, String name, List<Integer> course) {
    return new ScoreEntry(1, TEN_YEARS, value, day, name, course);
  }
}
