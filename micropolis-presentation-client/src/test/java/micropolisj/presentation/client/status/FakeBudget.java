package micropolisj.presentation.client.status;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.economy.BudgetView;

/** A budget with the given change of the funds in the last year. */
@Getter
@RequiredArgsConstructor
final class FakeBudget implements BudgetView {
  private final int cashFlow;
  private int cityTax;
  private int roadEffect;
  private int policeEffect;
  private int fireEffect;
  private int totalFunds;
  private double roadPercent;
  private double firePercent;
  private double policePercent;
}
