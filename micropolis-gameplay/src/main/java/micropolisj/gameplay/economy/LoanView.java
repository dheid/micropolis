package micropolisj.gameplay.economy;

/** Read access to the loan of a city. */
public interface LoanView {

  /** The money the city owes. */
  int getDebt();

  /** How much more the city may borrow now; 0 while the rule is off or the debt is at the limit. */
  int getAvailableCredit();

  /** The interest that has accrued in the running tax year and falls due at its settlement. */
  int getInterestDue();
}
