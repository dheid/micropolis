package micropolisj.presentation.client.budget;

import java.util.List;
import lombok.Getter;
import micropolisj.gameplay.economy.BudgetControl;
import micropolisj.gameplay.economy.BudgetNumbers;
import micropolisj.gameplay.economy.CityBudget;
import micropolisj.gameplay.economy.LoanControl;
import micropolisj.gameplay.statistics.FinancialHistory;

/** A budget that keeps what the player chose and offers it as the forecast. */
final class RecordingBudget implements BudgetControl {
  @Getter private final LoanControl loan = new CityBudget().getLoan();
  @Getter private int cityTax = 7;
  @Getter private double roadPercent = 1.0;
  @Getter private double firePercent = 1.0;
  @Getter private double policePercent = 1.0;

  @Override
  public void chooseCityTax(int percent) {
    cityTax = percent;
  }

  @Override
  public void fundRoads(double share) {
    roadPercent = share;
  }

  @Override
  public void fundFireStations(double share) {
    firePercent = share;
  }

  @Override
  public void fundPoliceStations(double share) {
    policePercent = share;
  }

  BudgetNumbers forecast() {
    BudgetNumbers numbers = new BudgetNumbers();
    numbers.setTaxRate(cityTax);
    numbers.setTaxIncome(cityTax * 100);
    numbers.setRoadPercent(roadPercent);
    numbers.setFirePercent(firePercent);
    numbers.setPolicePercent(policePercent);
    numbers.setRoadRequest(300);
    numbers.setRoadFunded((int) (300 * roadPercent));
    numbers.setPoliceRequest(200);
    numbers.setPoliceFunded((int) (200 * policePercent));
    numbers.setFireRequest(100);
    numbers.setFireFunded((int) (100 * firePercent));
    return numbers;
  }

  @Override
  public List<FinancialHistory> getHistory() {
    return List.of();
  }

  @Override
  public int getRoadEffect() {
    return 0;
  }

  @Override
  public int getPoliceEffect() {
    return 0;
  }

  @Override
  public int getFireEffect() {
    return 0;
  }

  @Override
  public int getTotalFunds() {
    return 0;
  }

  @Override
  public int getCashFlow() {
    return 0;
  }
}
