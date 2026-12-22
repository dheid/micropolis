package micropolisj.gameplay.checkpoint;

import java.util.EnumSet;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.census.Census;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;

/** The counts of the buildings that work only with power, which the layout of #1306 added. */
@RequiredArgsConstructor
final class WorkingCounterState implements Checkpointed {

  private static final Set<CensusCounter> WORKING_COUNTERS =
      EnumSet.range(CensusCounter.WORKING_STADIUM, CensusCounter.WORKING_AIRPORT);

  private final Census census;

  @Override
  public void sync(StateCursor state) {
    for (CensusCounter counter : WORKING_COUNTERS) {
      census.restore(counter, state.sync(census.get(counter)));
    }
  }

  /** Lets a checkpoint of an earlier layout start with no building at work. */
  void clear() {
    WORKING_COUNTERS.forEach(census::clear);
  }
}
