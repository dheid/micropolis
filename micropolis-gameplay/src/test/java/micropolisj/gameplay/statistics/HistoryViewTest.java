package micropolisj.gameplay.statistics;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class HistoryViewTest {

  @Test
  void offersTheEntriesOfItsChronicle() {
    History history = new History();

    history.getChronicle().enter(ChronicleEvent.FOUNDED, 0);

    assertThat(history.getChronicleEntries())
        .containsExactly(new ChronicleEntry(ChronicleEvent.FOUNDED, 0));
  }
}
