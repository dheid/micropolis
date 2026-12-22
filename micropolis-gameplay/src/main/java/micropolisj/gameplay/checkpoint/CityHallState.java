package micropolisj.gameplay.checkpoint;

import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.census.Census;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;

/** The count of the city halls, which the layout of #397 added. */
@RequiredArgsConstructor
final class CityHallState implements Checkpointed {

  private final Census census;

  @Override
  public void sync(StateCursor state) {
    census.restore(CensusCounter.CITY_HALL, state.sync(census.get(CensusCounter.CITY_HALL)));
  }

  /** A checkpoint of an earlier layout was taken before there were city halls. */
  void forget() {
    census.clear(CensusCounter.CITY_HALL);
  }
}
