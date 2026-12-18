package micropolisj.presentation.client.graph;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.statistics.History;
import org.junit.jupiter.api.Test;

/** Whether a range holds enough history for its curves to show a course. */
class GraphHistoryLengthTest {
  private final History history = new History();

  private boolean tooShort(int cityTime, TimePeriod period) {
    history.setCityTime(cityTime);
    GraphBoard board = new GraphBoard(history, new RecordingEvents());
    board.setPeriod(period);
    return board.view().historyTooShort();
  }

  @Test
  void aNewCityHasTooShortAHistory() {
    assertThat(tooShort(0, TimePeriod.TEN_YEARS)).isTrue();
  }

  @Test
  void twoCensusesMakeAHistory() {
    assertThat(tooShort(2 * History.WEEKS_PER_CENSUS, TimePeriod.TEN_YEARS)).isFalse();
  }

  @Test
  void theLongRangeNeedsTwoOfItsYearlyEntries() {
    assertThat(tooShort(95, TimePeriod.ONETWENTY_YEARS)).isTrue();
  }

  @Test
  void theLongRangeHasAHistoryAfterTwoYears() {
    assertThat(tooShort(96, TimePeriod.ONETWENTY_YEARS)).isFalse();
  }
}
