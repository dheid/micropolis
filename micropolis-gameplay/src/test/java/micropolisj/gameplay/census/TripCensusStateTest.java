package micropolisj.gameplay.census;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.state.StateCursor;
import micropolisj.gameplay.state.StateLayout;
import org.junit.jupiter.api.Test;

class TripCensusStateTest {

  private final TripCensus census = new TripCensus();

  private TripCensus copyThroughACheckpoint() {
    StateCursor writing = StateCursor.writing();
    census.sync(writing);
    TripCensus copy = new TripCensus();
    copy.sync(StateCursor.reading(writing.written(), StateLayout.CURRENT));
    return copy;
  }

  @Test
  void aCheckpointKeepsTheLastYear() {
    census.record(1);
    census.record(-1);
    census.closeYear();
    for (int i = 0; i < 7; i++) {
      census.record(1);
    }

    assertThat(copyThroughACheckpoint().getArrivedPercent()).hasValue(50);
  }

  @Test
  void aCheckpointKeepsTheRunningYear() {
    for (int i = 0; i < 7; i++) {
      census.record(1);
    }

    TripCensus copy = copyThroughACheckpoint();
    copy.closeYear();

    assertThat(copy.getArrivedPercent()).hasValue(100);
  }
}
