package micropolisj.presentation.client.score;

import static micropolisj.presentation.client.score.ScoreSamples.DAY;
import static micropolisj.presentation.client.score.ScoreSamples.RACE;
import static micropolisj.presentation.client.score.ScoreSamples.TEN_YEARS;
import static micropolisj.presentation.client.score.ScoreSamples.entry;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class LocalScoresTest {

  private final LocalScores scores = new LocalScores();

  @Test
  void listsMorePointsFirst() {
    scores.add(entry(1, 100));
    scores.add(entry(2, 200));

    assertThat(scores.entries(TEN_YEARS)).containsExactly(entry(2, 200), entry(1, 100));
  }

  @Test
  void listsTheShorterRaceFirst() {
    scores.add(entry(1, 200, RACE));
    scores.add(entry(2, 100, RACE));

    assertThat(scores.entries(RACE)).containsExactly(entry(2, 100, RACE), entry(1, 200, RACE));
  }

  @Test
  void listsTheEarlierDayAndThenTheLowerRunFirstAmongEqualValues() {
    ScoreEntry later = new ScoreEntry(1, TEN_YEARS, 100, DAY.plusDays(1), "Springfield", List.of());
    scores.add(later);
    scores.add(entry(3, 100));
    scores.add(entry(2, 100));

    assertThat(scores.entries(TEN_YEARS)).containsExactly(entry(2, 100), entry(3, 100), later);
  }

  @Test
  void keepsTheBetterResultOfARunThatComesAgain() {
    scores.add(entry(1, 100));
    scores.add(entry(1, 200));
    scores.add(entry(1, 150));

    assertThat(scores.entries(TEN_YEARS)).containsExactly(entry(1, 200));
  }

  @Test
  void dropsTheWorstWhenTheHundredAndFirstResultArrives() {
    IntStream.rangeClosed(1, 101).forEach(run -> scores.add(entry(run, run)));

    assertThat(scores.entries(TEN_YEARS)).hasSize(100).doesNotContain(entry(1, 1));
  }

  @Test
  void keepsEveryBoardApart() {
    scores.add(entry(1, 100));
    scores.add(entry(1, 500, RACE));

    assertThat(scores.boards()).containsExactly(TEN_YEARS, RACE);
  }

  @Test
  void forgetsABoardWithItsLastResult() {
    scores.add(entry(1, 100));

    scores.remove(entry(1, 100));

    assertThat(scores.boards()).isEmpty();
  }

  @Test
  void removesOnlyTheGivenResult() {
    scores.add(entry(1, 100));
    scores.add(entry(2, 200));

    scores.remove(entry(2, 200));

    assertThat(scores.entries(TEN_YEARS)).containsExactly(entry(1, 100));
  }
}
