package micropolisj.gameplay.economy;

import java.util.function.BooleanSupplier;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;

/**
 * The loan of a city in the modern mode (rule {@code MUNICIPAL_LOAN}): the debt, and the interest
 * that accrues on it week by week and is paid once a year with the settlement of the tax year.
 * Accruing weekly keeps a loan taken right after the settlement and repaid right before the next
 * one from being free.
 *
 * <p>Only borrowing needs the rule. A debt that is left when the rule is switched off keeps costing
 * interest and can be repaid, so that switching the rule is no way to cancel it.
 */
@RequiredArgsConstructor
public final class CityLoan implements LoanControl, Checkpointed {

  /** Debt that a city may borrow up to, the same on every game level, a few buildings' worth. */
  public static final int CREDIT_LIMIT = 10_000;

  /**
   * Interest per year in percent of the debt; high enough to make the player repay, low enough that
   * a loan for one power plant stays worth it.
   */
  public static final int INTEREST_PERCENT = 10;

  /** Bound of the debt, so that unpaid interest cannot overflow it. */
  public static final int MAXIMUM_DEBT = 1_000_000;

  private static final int PERCENT = 100;

  private final CityBudget budget;
  private final BooleanSupplier ruleIsOn;
  private final Runnable fundsChanged;

  @Getter private int debt;

  /** The sum of the debts of the weeks of the running year. */
  private int accruedInterest;

  @Override
  public int getAvailableCredit() {
    return ruleIsOn.getAsBoolean() ? Math.max(0, CREDIT_LIMIT - debt) : 0;
  }

  @Override
  public int getInterestDue() {
    return interestOf(accruedInterest);
  }

  @Override
  public void borrow(int amount) {
    int lent = Math.max(0, Math.min(amount, getAvailableCredit()));
    debt += lent;
    budget.setTotalFunds(budget.getTotalFunds() + lent);
    if (lent > 0) {
      fundsChanged.run();
    }
  }

  @Override
  public void repay(int amount) {
    int repaid = Math.max(0, Math.min(amount, Math.min(debt, budget.getTotalFunds())));
    debt -= repaid;
    budget.setTotalFunds(budget.getTotalFunds() - repaid);
    if (repaid > 0) {
      fundsChanged.run();
    }
  }

  /** The debt and the interest of the running year, as a city file keeps them. */
  public LoanBalance getBalance() {
    return new LoanBalance(debt, accruedInterest);
  }

  /** Takes over the balance of a loaded city; a city file without a loan restores none. */
  public void restore(LoanBalance balance) {
    debt = balance.debt();
    accruedInterest = balance.accruedInterest();
  }

  /** Forgets the debt, as a city that was loaded or is new starts without one. */
  public void clear() {
    debt = 0;
    accruedInterest = 0;
  }

  /** Books the interest of one week: the debt of that week. */
  public void accrueWeek() {
    accruedInterest += debt;
  }

  /**
   * Settles the interest of the year: the funds pay what they can and the debt grows by the rest,
   * up to {@link #MAXIMUM_DEBT}.
   *
   * @param funds what the city can pay with
   * @return the part of the interest that the funds paid
   */
  public int chargeInterest(int funds) {
    int due = getInterestDue();
    int paid = Math.min(due, funds);
    debt = Math.min(MAXIMUM_DEBT, debt + due - paid);
    accruedInterest = 0;
    return paid;
  }

  private static int interestOf(int weeklyDebts) {
    return (int) ((long) weeklyDebts * INTEREST_PERCENT / ((long) PERCENT * TaxCollector.TAXFREQ));
  }

  @Override
  public void sync(StateCursor state) {
    debt = state.sync(debt);
    accruedInterest = state.sync(accruedInterest);
  }
}
