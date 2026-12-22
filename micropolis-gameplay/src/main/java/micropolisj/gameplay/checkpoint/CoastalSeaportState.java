package micropolisj.gameplay.checkpoint;

import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.census.Census;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;

/** The count of the seaports at the water, which the layout of #1399 added. */
@RequiredArgsConstructor
final class CoastalSeaportState implements Checkpointed {

  private final Census census;

  @Override
  public void sync(StateCursor state) {
    census.restore(
        CensusCounter.COASTAL_SEAPORT, state.sync(census.get(CensusCounter.COASTAL_SEAPORT)));
  }

  /**
   * Lets a checkpoint of an earlier layout take every seaport as one at the water, so that no trade
   * is lost until the next scan.
   */
  void assumeAllCoastal() {
    census.restore(CensusCounter.COASTAL_SEAPORT, census.get(CensusCounter.SEAPORT));
  }
}
