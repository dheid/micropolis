package micropolisj.presentation.client.graph;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.statistics.History;
import org.junit.jupiter.api.Test;

/** A curve carries the numbers behind its heights, so that a screen reader can say them. */
class GraphCurveValuesTest {
  private final History history = new History();

  private GraphCurve money(TimePeriod period) {
    GraphBoard board = new GraphBoard(history, new RecordingEvents());
    board.setPeriod(period);
    return board.view().curves().stream()
        .filter(curve -> curve.data() == GraphData.MONEY)
        .findFirst()
        .orElseThrow();
  }

  @Test
  void carriesTheNewestEntryOfTheShortRange() {
    history.getMoney()[0] = 4200;

    assertThat(money(TimePeriod.TEN_YEARS).latestValue()).isEqualTo(4200);
  }

  @Test
  void carriesTheNewestEntryOfTheLongRange() {
    history.getMoney()[120] = 7;

    assertThat(money(TimePeriod.ONETWENTY_YEARS).latestValue()).isEqualTo(7);
  }

  @Test
  void countsTheChangeSinceTheOldestShownEntry() {
    history.getMoney()[0] = 300;
    history.getMoney()[119] = 100;

    assertThat(money(TimePeriod.TEN_YEARS).change()).isEqualTo(200);
  }

  @Test
  void countsAFallAsNegative() {
    history.getMoney()[0] = 50;
    history.getMoney()[119] = 80;

    assertThat(money(TimePeriod.TEN_YEARS).change()).isEqualTo(-30);
  }
}
