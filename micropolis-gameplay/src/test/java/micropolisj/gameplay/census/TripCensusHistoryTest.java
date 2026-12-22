package micropolisj.gameplay.census;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.state.StateCursor;
import micropolisj.gameplay.state.StateLayout;
import org.junit.jupiter.api.Test;

/** The share of the year before the last one, which the evaluation compares with (#1275). */
class TripCensusHistoryTest {

  private final TripCensus census = new TripCensus();

  private void year(int arrived, int failed) {
    for (int i = 0; i < arrived; i++) {
      census.record(1);
    }
    for (int i = 0; i < failed; i++) {
      census.record(0);
    }
    census.closeYear();
  }

  @Test
  void keepsTheShareOfTheYearBefore() {
    year(4, 1);
    year(9, 1);

    assertThat(census.getArrivedPercentBefore()).hasValue(80);
  }

  @Test
  void hasNoYearBeforeAfterTheFirstYear() {
    year(4, 1);

    assertThat(census.getArrivedPercentBefore()).isEmpty();
  }

  @Test
  void aYearWithoutTripsLeavesNoShareBefore() {
    year(0, 0);
    year(1, 0);

    assertThat(census.getArrivedPercentBefore()).isEmpty();
  }

  @Test
  void aClearedCensusForgetsTheYearBefore() {
    year(4, 1);
    year(9, 1);
    census.clear();

    assertThat(census.getArrivedPercentBefore()).isEmpty();
  }

  @Test
  void aCheckpointKeepsTheYearBefore() {
    year(4, 1);
    year(9, 1);
    StateCursor writing = StateCursor.writing();
    census.sync(writing);
    TripCensus copy = new TripCensus();
    copy.sync(StateCursor.reading(writing.written(), StateLayout.CURRENT));

    assertThat(copy.getArrivedPercentBefore()).hasValue(80);
  }
}
