package micropolisj.gameplay.economy;

/** What the player does with the loan of the city. */
public interface LoanControl extends LoanView {

  /** Borrows up to the amount, as far as the available credit reaches, and adds it to the funds. */
  void borrow(int amount);

  /** Repays up to the amount, as far as the debt and the funds reach. */
  void repay(int amount);
}
