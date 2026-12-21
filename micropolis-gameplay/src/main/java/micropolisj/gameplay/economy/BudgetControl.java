package micropolisj.gameplay.economy;

import java.util.List;
import micropolisj.gameplay.statistics.FinancialHistory;

/** What the player sets in the budget form, and what it shows of the past. */
public interface BudgetControl extends BudgetView {

  /** Sets the tax rate in percent. */
  void chooseCityTax(int percent);

  /** Sets the wanted funding of roads and rails, 1 is full. */
  void fundRoads(double share);

  /** Sets the wanted funding of the fire stations, 1 is full. */
  void fundFireStations(double share);

  /** Sets the wanted funding of the police stations, 1 is full. */
  void fundPoliceStations(double share);

  /** The loan of the city, which the player takes out and repays where the money is managed. */
  LoanControl getLoan();

  /** The balances of the past years, the latest first. */
  List<FinancialHistory> getHistory();
}
