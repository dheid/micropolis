package micropolisj.gameplay.statistics;

import lombok.Getter;
import lombok.Setter;

/** Snapshot of the finances at one tax collection. */
public class FinancialHistory {
  @Getter @Setter private int cityTime;

  @Getter @Setter private int totalFunds;

  @Getter @Setter private int taxIncome;

  @Getter @Setter private int operatingExpenses;
}
