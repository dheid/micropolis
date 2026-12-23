package micropolisj.presentation.client.tutorial;

import java.util.function.Supplier;
import micropolisj.gameplay.economy.BudgetNumbers;
import micropolisj.gameplay.economy.BudgetView;
import micropolisj.gameplay.economy.LoanView;

/**
 * The money of the city a lesson watches.
 *
 * @param forecast what the running tax year brings at the rates chosen now
 * @param budget the funds and the result of the last year
 * @param loan what the city owes
 */
public record LessonAccounts(Supplier<BudgetNumbers> forecast, BudgetView budget, LoanView loan) {

  /**
   * What a year brings in, less what the chosen funds of roads and stations ask for. Not what is
   * paid to them, which a town without money cuts until the year seems balanced.
   */
  public int yearlyBalance() {
    BudgetNumbers year = forecast.get();
    return year.getTaxIncome()
        - share(year.getRoadRequest(), budget.getRoadPercent())
        - share(year.getFireRequest(), budget.getFirePercent())
        - share(year.getPoliceRequest(), budget.getPolicePercent());
  }

  private static int share(int request, double part) {
    return (int) Math.round(request * part);
  }

  /** The change of the funds in the last tax year. */
  public int cashFlow() {
    return budget.getCashFlow();
  }

  public int debt() {
    return loan.getDebt();
  }
}
