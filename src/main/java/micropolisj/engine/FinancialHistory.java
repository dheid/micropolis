package micropolisj.engine;

import lombok.Getter;
import lombok.Setter;

public class FinancialHistory {
  @Getter @Setter private int cityTime;

  @Getter @Setter private int totalFunds;

  @Getter @Setter private int taxIncome;

  @Getter @Setter private int operatingExpenses;
}
