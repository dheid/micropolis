package micropolisj.presentation.client.score.recording;

import java.util.List;
import java.util.function.Consumer;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.economy.BudgetControl;
import micropolisj.gameplay.economy.LoanControl;
import micropolisj.gameplay.move.PlayerMove;
import micropolisj.gameplay.move.RatesMove;
import micropolisj.gameplay.statistics.FinancialHistory;

/**
 * The budget of the played city, which notes all its rates after each change of one of them, and
 * what each change of its loan really paid.
 */
@RequiredArgsConstructor
final class NotedBudget implements BudgetControl {
  private final BudgetControl budget;
  private final Consumer<PlayerMove> notes;

  @Override
  public void chooseCityTax(int percent) {
    change(() -> budget.chooseCityTax(percent));
  }

  @Override
  public void fundRoads(double share) {
    change(() -> budget.fundRoads(share));
  }

  @Override
  public void fundFireStations(double share) {
    change(() -> budget.fundFireStations(share));
  }

  @Override
  public void fundPoliceStations(double share) {
    change(() -> budget.fundPoliceStations(share));
  }

  @Override
  public LoanControl getLoan() {
    return new NotedLoan(budget.getLoan(), notes);
  }

  @Override
  public List<FinancialHistory> getHistory() {
    return budget.getHistory();
  }

  @Override
  public int getCityTax() {
    return budget.getCityTax();
  }

  @Override
  public int getRoadEffect() {
    return budget.getRoadEffect();
  }

  @Override
  public int getPoliceEffect() {
    return budget.getPoliceEffect();
  }

  @Override
  public int getFireEffect() {
    return budget.getFireEffect();
  }

  @Override
  public int getTotalFunds() {
    return budget.getTotalFunds();
  }

  @Override
  public int getCashFlow() {
    return budget.getCashFlow();
  }

  @Override
  public double getRoadPercent() {
    return budget.getRoadPercent();
  }

  @Override
  public double getFirePercent() {
    return budget.getFirePercent();
  }

  @Override
  public double getPolicePercent() {
    return budget.getPolicePercent();
  }

  private void change(Runnable setting) {
    RatesMove before = rates();
    setting.run();
    RatesMove after = rates();
    if (!after.equals(before)) {
      notes.accept(after);
    }
  }

  private RatesMove rates() {
    return new RatesMove(
        budget.getCityTax(),
        budget.getRoadPercent(),
        budget.getPolicePercent(),
        budget.getFirePercent());
  }
}
