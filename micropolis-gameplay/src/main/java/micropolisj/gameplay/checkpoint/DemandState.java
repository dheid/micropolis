package micropolisj.gameplay.checkpoint;

import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.census.Demand;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;

/** The demand for new zones; a city file keeps only its valves. */
@RequiredArgsConstructor
final class DemandState implements Checkpointed {

  private final Demand demand;

  @Override
  public void sync(StateCursor state) {
    demand.setTotalPopulation(state.sync(demand.getTotalPopulation()));
    demand.setResValve(state.sync(demand.getResValve()));
    demand.setComValve(state.sync(demand.getComValve()));
    demand.setIndValve(state.sync(demand.getIndValve()));
    demand.setResCap(state.sync(demand.isResCap()));
    demand.setComCap(state.sync(demand.isComCap()));
    demand.setIndCap(state.sync(demand.isIndCap()));
  }
}
