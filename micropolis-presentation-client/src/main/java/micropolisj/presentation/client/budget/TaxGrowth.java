package micropolisj.presentation.client.budget;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** How a tax rate moves the growth of the city, in words. */
@RequiredArgsConstructor
public enum TaxGrowth {
  DRAWS_STRONGLY("budgetdlg.tax_growth.draws_strongly"),
  DRAWS("budgetdlg.tax_growth.draws"),
  NEUTRAL("budgetdlg.tax_growth.neutral"),
  HOLDS_BACK("budgetdlg.tax_growth.holds_back"),
  HOLDS_BACK_STRONGLY("budgetdlg.tax_growth.holds_back_strongly");

  // from these bonuses of TaxAppeal on the pull or the push is a strong one
  private static final int STRONG_PULL_FROM = 100;
  private static final int STRONG_PUSH_BELOW = -150;

  /** The key of the sentence in the GUI texts. */
  @Getter private final String key;

  /** The level of a bonus of the demand, as {@code TaxAppeal} counts it. */
  static TaxGrowth fromBonus(int bonus) {
    if (bonus >= STRONG_PULL_FROM) {
      return DRAWS_STRONGLY;
    }
    if (bonus > 0) {
      return DRAWS;
    }
    if (bonus == 0) {
      return NEUTRAL;
    }
    return bonus >= STRONG_PUSH_BELOW ? HOLDS_BACK : HOLDS_BACK_STRONGLY;
  }
}
