package micropolisj.gameplay.statistics;

import lombok.Getter;
import lombok.Setter;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;

/** Snapshot of the finances at one tax collection. */
public class FinancialHistory implements Checkpointed {
  @Getter @Setter private int cityTime;

  @Getter @Setter private int totalFunds;

  @Getter @Setter private int taxIncome;

  @Getter @Setter private int operatingExpenses;

  @Override
  public void sync(StateCursor state) {
    cityTime = state.sync(cityTime);
    totalFunds = state.sync(totalFunds);
    taxIncome = state.sync(taxIncome);
    operatingExpenses = state.sync(operatingExpenses);
  }
}
