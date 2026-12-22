package micropolisj.gameplay.checkpoint;

import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.census.Census;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;

/** The counts of the open-air stages and large parks, which the layout of #1141 added. */
@RequiredArgsConstructor
final class CultureBuildingState implements Checkpointed {

  private final Census census;

  @Override
  public void sync(StateCursor state) {
    sync(state, CensusCounter.OPEN_AIR_STAGE);
    sync(state, CensusCounter.LARGE_PARK);
  }

  private void sync(StateCursor state, CensusCounter counter) {
    census.restore(counter, state.sync(census.get(counter)));
  }

  /** A checkpoint of an earlier layout was taken before there were stages and large parks. */
  void forget() {
    census.clear(CensusCounter.OPEN_AIR_STAGE);
    census.clear(CensusCounter.LARGE_PARK);
  }
}
