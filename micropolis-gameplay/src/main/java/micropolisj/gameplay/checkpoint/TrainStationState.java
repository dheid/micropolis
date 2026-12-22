package micropolisj.gameplay.checkpoint;

import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.census.Census;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;

/** The count of the train stations, which the layout of #1145 added. */
@RequiredArgsConstructor
final class TrainStationState implements Checkpointed {

  private final Census census;

  @Override
  public void sync(StateCursor state) {
    census.restore(
        CensusCounter.TRAIN_STATION, state.sync(census.get(CensusCounter.TRAIN_STATION)));
  }

  /** A checkpoint of an earlier layout was taken before there were train stations. */
  void forget() {
    census.clear(CensusCounter.TRAIN_STATION);
  }
}
