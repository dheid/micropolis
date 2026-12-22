package micropolisj.gameplay.checkpoint;

import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.census.Census;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;

/** The count of the wind power plants, which the layout of #398 added. */
@RequiredArgsConstructor
final class WindPlantState implements Checkpointed {

  private final Census census;

  @Override
  public void sync(StateCursor state) {
    census.restore(CensusCounter.WIND_PLANT, state.sync(census.get(CensusCounter.WIND_PLANT)));
  }

  /** A checkpoint of an earlier layout was taken before there were wind plants. */
  void forget() {
    census.clear(CensusCounter.WIND_PLANT);
  }
}
