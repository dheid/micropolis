package micropolisj.presentation.client.graph;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.offset;

import micropolisj.gameplay.statistics.ChronicleEvent;
import micropolisj.gameplay.statistics.History;
import org.junit.jupiter.api.Test;

class GraphMomentStepTest {
  private static final int YEAR = 48;

  private final History history = new History();
  private final GraphBoard board = new GraphBoard(history, new RecordingEvents(), () -> true);

  private GraphView viewOfATax(int now, int taxTime) {
    history.setCityTime(now);
    history.getChronicle().enter(ChronicleEvent.TAXES_RAISED, taxTime);
    return board.view();
  }

  @Test
  void standsWhereTheYearMarkOfItsTimeStands() {
    GraphView view = viewOfATax(20 * YEAR + 20, 18 * YEAR);

    assertThat(view.moments().get(0).step())
        .isCloseTo(
            view.years().stream().filter(mark -> mark.year() == 1918).findFirst().get().step(),
            offset(1e-9));
  }

  @Test
  void standsAtTheNewestPointOfTheCurvesWhenItIsNew() {
    GraphView view = viewOfATax(20 * YEAR, 20 * YEAR);

    assertThat(view.moments().get(0).step()).isEqualTo(119.0);
  }

  @Test
  void neverStandsLeftOfThePlot() {
    GraphView view = viewOfATax(20 * YEAR, 10 * YEAR);

    assertThat(view.moments().get(0).step()).isZero();
  }

  @Test
  void listsNothingForAClassicCity() {
    GraphBoard classic = new GraphBoard(history, new RecordingEvents());
    history.getChronicle().enter(ChronicleEvent.TAXES_RAISED, 0);

    assertThat(classic.view().moments()).isEmpty();
  }
}
