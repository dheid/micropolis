package micropolisj.gameplay.checkpoint;

import static com.google.common.base.Preconditions.checkNotNull;

import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.census.Demand;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;
import micropolisj.gameplay.state.StateLayout;
import micropolisj.gameplay.view.DemandBrake;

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

  /** Syncs what holds the demand back, which checkpoints of earlier games do not hold. */
  void syncBrakes(StateCursor state) {
    state.since(StateLayout.DEMAND_BRAKES, this::syncEachBrake, this::forgetBrakes);
  }

  private void syncEachBrake(StateCursor state) {
    demand.setResBrake(syncBrake(state, demand.getResBrake()));
    demand.setComBrake(syncBrake(state, demand.getComBrake()));
    demand.setIndBrake(syncBrake(state, demand.getIndBrake()));
  }

  private void forgetBrakes() {
    demand.setResBrake(DemandBrake.NONE);
    demand.setComBrake(DemandBrake.NONE);
    demand.setIndBrake(DemandBrake.NONE);
  }

  private static DemandBrake syncBrake(StateCursor state, DemandBrake brake) {
    return checkNotNull(state.sync(brake, DemandBrake.class), "a demand without a brake");
  }
}
