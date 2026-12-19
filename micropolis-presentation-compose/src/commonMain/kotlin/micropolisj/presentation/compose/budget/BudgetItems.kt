package micropolisj.presentation.compose.budget

/** The texts of the budget form, all localized by the caller. */
public class BudgetTexts(
  public val taxesSection: String,
  public val taxRateHeader: String,
  public val annualReceiptsHeader: String,
  public val fundingSection: String,
  public val departmentHeader: String,
  public val levelHeader: String,
  public val requestedHeader: String,
  public val allocationHeader: String,
  public val cashFlowSection: String,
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

/** Whether an amount adds to the funds, takes from them or is a balance itself. */
public enum class AmountTone {
  NEUTRAL,
  GAIN,
  LOSS,
}

/** A formatted amount of the balance table, its sign included, and its [tone]. */
public class AmountItem(public val text: String, public val tone: AmountTone)

/** A year of the balance table: a [header] above one amount per row. */
public class BalanceColumnItem(public val header: String, public val cells: List<AmountItem>)

/**
 * The balance table: the [title] above the names of the [rows], then one column per year; the last
 * row closes the year.
 */
public class BalanceItems(
  public val title: String,
  public val rows: List<String>,
  public val years: List<BalanceColumnItem>,
)
