package micropolisj.presentation.views.panel;

import micropolisj.gameplay.economy.BudgetView;

/** A budget with given funds and yearly change, fully funded. */
record FixedBudget(int funds, int change) implements BudgetView {

  @Override
  public int getCityTax() {
    return 7;
  }

  @Override
  public int getRoadEffect() {
    return 32;
  }

  @Override
  public int getPoliceEffect() {
    return 1000;
  }

  @Override
  public int getFireEffect() {
    return 1000;
  }

  @Override
  public int getTotalFunds() {
    return funds;
  }

  @Override
  public int getCashFlow() {
    return change;
  }

  @Override
  public double getRoadPercent() {
    return 1.0;
  }

  @Override
  public double getFirePercent() {
    return 1.0;
  }

  @Override
  public double getPolicePercent() {
    return 1.0;
  }
}
