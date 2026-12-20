package micropolisj.gameplay.checkpoint;

import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.census.BudgetCensus;
import micropolisj.gameplay.census.Census;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;

/** What the city has counted so far; a map scan fills the counts over several steps. */
@RequiredArgsConstructor
final class CensusState implements Checkpointed {

  private final Census census;

  @Override
  public void sync(StateCursor state) {
    for (CensusCounter counter : CensusCounter.values()) {
      census.restore(counter, state.sync(census.get(counter)));
    }
    census.setNeedHospital(state.sync(census.getNeedHospital()));
    census.setNeedChurch(state.sync(census.getNeedChurch()));
    BudgetCensus budget = census.getBudgetCensus();
    census.setBudgetCensus(
        new BudgetCensus(
            state.sync(budget.totalPop()),
            state.sync(budget.roadTotal()),
            state.sync(budget.railTotal()),
            state.sync(budget.fireStationCount()),
            state.sync(budget.policeCount())));
  }
}
