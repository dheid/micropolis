package micropolisj.presentation.client.graph;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.statistics.ChronicleEvent;
import micropolisj.gameplay.statistics.History;
import org.junit.jupiter.api.Test;

class GraphMomentListTest {
  private final History history = new History();
  private final GraphBoard board = new GraphBoard(history, new RecordingEvents(), () -> true);

  @Test
  void listsNothingWithoutAChronicle() {
    assertThat(board.view().moments()).isEmpty();
  }

  @Test
  void listsTheOldestMomentFirst() {
    history.setCityTime(400);
    history.getChronicle().enter(ChronicleEvent.TAXES_RAISED, 200);
    history.getChronicle().enter(ChronicleEvent.FOUNDED, 0);

    assertThat(board.view().moments())
        .extracting(GraphMoment::event)
        .containsExactly(ChronicleEvent.FOUNDED, ChronicleEvent.TAXES_RAISED);
  }

  @Test
  void listsEveryMomentOfTheSameTime() {
    history.getChronicle().enter(ChronicleEvent.FOUNDED, 0);
    history.getChronicle().enter(ChronicleEvent.TAXES_RAISED, 0);
    history.getChronicle().enter(ChronicleEvent.FIRST_SEAPORT, 0);

    assertThat(board.view().moments())
        .extracting(GraphMoment::event)
        .containsExactly(
            ChronicleEvent.FOUNDED, ChronicleEvent.TAXES_RAISED, ChronicleEvent.FIRST_SEAPORT);
  }

  @Test
  void dropsTheMomentsOfAReplacedCity() {
    history.getChronicle().enter(ChronicleEvent.FOUNDED, 0);

    board.showCity(new History(), new RecordingEvents(), () -> true);

    assertThat(board.view().moments()).isEmpty();
  }
}
