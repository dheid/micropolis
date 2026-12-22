package micropolisj.presentation.client.graph;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.gameplay.statistics.ChronicleEvent;
import micropolisj.gameplay.statistics.History;
import org.junit.jupiter.api.Test;

class GraphMomentPositionTest {
  private static final int SHORT_NOW = 1000;
  private static final int LONG_NOW = 7200;

  private final History history = new History();

  private List<GraphMoment> momentsOfATax(int now, int taxTime, TimePeriod period) {
    history.setCityTime(now);
    history.getChronicle().enter(ChronicleEvent.TAXES_RAISED, taxTime);
    GraphBoard board = new GraphBoard(history, new RecordingEvents(), () -> true);
    board.setPeriod(period);
    return board.view().moments();
  }

  @Test
  void placesAMomentOfTheNewestCensusAtTheRightEnd() {
    assertThat(momentsOfATax(SHORT_NOW, SHORT_NOW, TimePeriod.TEN_YEARS))
        .containsExactly(new GraphMoment(ChronicleEvent.TAXES_RAISED, SHORT_NOW, 1.0));
  }

  @Test
  void placesAMomentHalfTheRangeAgoInTheMiddle() {
    assertThat(momentsOfATax(SHORT_NOW, SHORT_NOW - 240, TimePeriod.TEN_YEARS))
        .extracting(GraphMoment::position)
        .containsExactly(0.5);
  }

  @Test
  void placesAMomentAWholeRangeAgoAtTheLeftEnd() {
    assertThat(momentsOfATax(SHORT_NOW, SHORT_NOW - 480, TimePeriod.TEN_YEARS))
        .extracting(GraphMoment::position)
        .containsExactly(0.0);
  }

  @Test
  void leavesOutAMomentOlderThanTheRange() {
    assertThat(momentsOfATax(SHORT_NOW, SHORT_NOW - 481, TimePeriod.TEN_YEARS)).isEmpty();
  }

  @Test
  void placesAnOlderMomentInTheLongRange() {
    assertThat(momentsOfATax(LONG_NOW, LONG_NOW - 2880, TimePeriod.ONETWENTY_YEARS))
        .extracting(GraphMoment::position)
        .containsExactly(0.5);
  }

  @Test
  void keepsAMomentAfterTheNewestCensusAtTheRightEnd() {
    assertThat(momentsOfATax(SHORT_NOW, SHORT_NOW + 3, TimePeriod.TEN_YEARS))
        .extracting(GraphMoment::position)
        .containsExactly(1.0);
  }

  @Test
  void keepsAMomentAfterTheNewestEntryOfTheLongRangeAtTheRightEnd() {
    assertThat(momentsOfATax(LONG_NOW + 44, LONG_NOW + 40, TimePeriod.ONETWENTY_YEARS))
        .extracting(GraphMoment::position)
        .containsExactly(1.0);
  }
}
