package micropolisj.gameplay.checkpoint;

import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.census.Census;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;

/** The count of the museums, which the layout of #396 added. */
@RequiredArgsConstructor
final class MuseumState implements Checkpointed {

  private final Census census;

  @Override
  public void sync(StateCursor state) {
    census.restore(CensusCounter.MUSEUM, state.sync(census.get(CensusCounter.MUSEUM)));
  }

  /** A checkpoint of an earlier layout was taken before there were museums. */
  void forget() {
    census.clear(CensusCounter.MUSEUM);
  }
}
