package micropolisj.presentation.client.score.standing;

import static micropolisj.presentation.client.score.ScoreCategory.AFTER_10_YEARS;
import static micropolisj.presentation.client.score.ScoreCategory.RACE_TO_10_000;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.util.List;
import org.junit.jupiter.api.Test;

class StandingsTest {

  private static final List<Integer> POINTS = List.of(900, 700, 700, 400, 300);

  @Test
  void tellsTheRankTheWayUpAndTheShare() {
    assertThat(Standings.among(POINTS, 400, AFTER_10_YEARS))
        .isEqualTo(new Standing(4, 5, 2, 301, 25, /* best= */ false));
  }

  @Test
  void letsEqualValuesShareARank() {
    assertThat(Standings.among(POINTS, 700, AFTER_10_YEARS))
        .isEqualTo(new Standing(2, 5, 1, 201, 50, /* best= */ false));
  }

  @Test
  void hasNothingAboveTheFirst() {
    assertThat(Standings.among(POINTS, 900, AFTER_10_YEARS))
        .isEqualTo(new Standing(1, 5, 0, 0, 100, /* best= */ true));
  }

  @Test
  void hasNothingBelowTheLast() {
    assertThat(Standings.among(POINTS, 300, AFTER_10_YEARS))
        .isEqualTo(new Standing(5, 5, 4, 101, 0, /* best= */ false));
  }

  @Test
  void isTheBestWithoutAShareWhenItIsTheOnlyOne() {
    assertThat(Standings.among(List.of(500), 500, AFTER_10_YEARS))
        .isEqualTo(new Standing(1, 1, 0, 0, 0, /* best= */ true));
  }

  @Test
  void roundsTheShareDown() {
    assertThat(Standings.among(List.of(4, 3, 2, 1), 3, AFTER_10_YEARS).share()).isEqualTo(66);
  }

  @Test
  void countsTheWeeksToBeFasterInARace() {
    assertThat(Standings.among(List.of(200, 300), 300, RACE_TO_10_000))
        .isEqualTo(new Standing(2, 2, 1, 101, 0, /* best= */ false));
  }

  @Test
  void refusesValuesThatDoNotStartWithTheBest() {
    assertThatIllegalArgumentException()
        .isThrownBy(() -> Standings.among(List.of(300, 200), 200, RACE_TO_10_000));
  }

  @Test
  void refusesAResultThatIsNotAmongTheValues() {
    assertThatIllegalArgumentException()
        .isThrownBy(() -> Standings.among(POINTS, 500, AFTER_10_YEARS));
  }
}
