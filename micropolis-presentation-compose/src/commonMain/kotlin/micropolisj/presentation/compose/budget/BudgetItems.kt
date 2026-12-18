package micropolisj.presentation.compose.budget

/** The texts of the budget form, all localized by the caller. */
public class BudgetTexts(
  public val taxRateHeader: String,
  public val annualReceiptsHeader: String,
  public val taxRevenue: String,
  public val fundingLevelHeader: String,
  public val requestedHeader: String,
  public val allocationHeader: String,
  public val reset: String,
  public val apply: String,
  public val cancel: String,
  public val autoBudget: String,
  public val pauseGame: String,
)

/**
 * A service that the player funds: its [label], the funding level in whole [percent] and the
 * formatted amounts that it requests and is paid.
 */
public class FundItem(
  public val label: String,
  public val percent: Int,
  public val request: String,
  public val allocation: String,
)

/** A column of the balance table: a [header] above one formatted cell per row. */
public class BalanceColumnItem(public val header: String, public val cells: List<String>)
