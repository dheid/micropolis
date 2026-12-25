package micropolisj.presentation.client.score.listing;

import static micropolisj.presentation.client.score.listing.Results.TEN_YEARS;
import static micropolisj.presentation.client.score.listing.Results.founded;
import static micropolisj.presentation.client.score.listing.Results.shown;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import micropolisj.presentation.client.score.ScoreEntry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The course of a result beside the best of its board. */
class CourseChartTest {

  @BeforeEach
  void english() {
    Locale.setDefault(Locale.US);
  }

  private static ScoreEntry best() {
    return Facts.result(TEN_YEARS, 2, 900, List.of(100, 500, 900), null);
  }

  private static ScoreEntry own(List<Integer> course) {
    return Facts.result(TEN_YEARS, 1, 400, course, null);
  }

  /** The chart of the city being played, which is the second of the board. */
  private static Optional<CourseChart> chart(ScoreEntry... entries) {
    return shown(founded(1), entries).view().details().orElseThrow().chart();
  }

  @Test
  void drawsTheResultBesideTheBest() {
    CourseChart chart = chart(best(), own(List.of(50, 400))).orElseThrow();

    assertThat(List.of(chart.own(), chart.best()))
        .containsExactly(List.of(50, 400), List.of(100, 500, 900));
  }

  @Test
  void drawsOneLineForTheBestItself() {
    assertThat(chart(best()).orElseThrow().best()).isEmpty();
  }

  @Test
  void saysTheSameInWords() {
    assertThat(chart(best(), own(List.of(50, 400))).orElseThrow().sentences())
        .containsExactly(
            "This Result: 50 points in year 1, 400 points in year 2.",
            "Best: 100 points in year 1, 900 points in year 3.");
  }

  @Test
  void saysACourseOfOneYear() {
    assertThat(chart(own(List.of(1))).orElseThrow().sentences())
        .containsExactly("Best: 1 point in year 1.");
  }

  @Test
  void spansTheYearsAndPointsOfBothLines() {
    CourseChart chart = chart(best(), own(List.of(50, 400))).orElseThrow();

    assertThat(List.of(chart.top(), chart.firstYear(), chart.lastYear()))
        .containsExactly("900", "Year 1", "Year 3");
  }

  @Test
  void drawsNothingForAResultWithoutACourse() {
    assertThat(chart(best(), own(List.of()))).isEmpty();
  }
}
