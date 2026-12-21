package micropolisj.gameplay.economy;

/**
 * What a city owes: the debt and the interest of the running year that is not charged yet. A city
 * file keeps it, so that saving and loading cannot cancel a debt. Both values are kept within what
 * the loan can produce, because a city file is untrusted: negative values become 0, the debt is
 * limited to {@link CityLoan#MAXIMUM_DEBT} and the accrued interest, the sum of the debts of the
 * weeks of a year, to that debt in every week.
 *
 * @param debt the money to repay
 * @param accruedInterest the sum of the debts of the weeks of the running year
 */
public record LoanBalance(int debt, int accruedInterest) {

  /** A city without a loan. */
  public static final LoanBalance NONE = new LoanBalance(0, 0);

  private static final long MAXIMUM_ACCRUED_INTEREST =
      (long) CityLoan.MAXIMUM_DEBT * TaxCollector.TAXFREQ;

  public LoanBalance {
    debt = Math.clamp(debt, 0, CityLoan.MAXIMUM_DEBT);
    accruedInterest = (int) Math.clamp(accruedInterest, 0, MAXIMUM_ACCRUED_INTEREST);
  }

  /** Whether the city owes nothing and has no interest to settle, so that a file keeps no loan. */
  public boolean isNone() {
    return debt == 0 && accruedInterest == 0;
  }
}
