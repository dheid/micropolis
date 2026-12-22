package micropolisj.gameplay.checkpoint;

import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.census.Census;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;

/** The count of the solar power plants, which the layout of #1143 added. */
@RequiredArgsConstructor
final class SolarPlantState implements Checkpointed {

  private final Census census;

  @Override
  public void sync(StateCursor state) {
    census.restore(CensusCounter.SOLAR_PLANT, state.sync(census.get(CensusCounter.SOLAR_PLANT)));
  }

  /** A checkpoint of an earlier layout was taken before there were solar plants. */
  void forget() {
    census.clear(CensusCounter.SOLAR_PLANT);
  }
}
